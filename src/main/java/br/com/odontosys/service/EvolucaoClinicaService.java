package br.com.odontosys.service;
import br.com.odontosys.model.*;
import br.com.odontosys.repository.*;
import br.com.odontosys.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
@Service
public class EvolucaoClinicaService {
    private final ConsultaRepository consultas;
    private final DentistaRepository dentistas;
    private final EvolucaoClinicaRepository evolucoes;
    public EvolucaoClinicaService(ConsultaRepository consultas, DentistaRepository dentistas, EvolucaoClinicaRepository evolucoes) {
        this.consultas=consultas; this.dentistas=dentistas; this.evolucoes=evolucoes;
    }
    // Na Etapa 3, o e-mail deverá vir exclusivamente do usuário autenticado pelo Spring Security.
    @Transactional
    public EvolucaoClinica registrar(Long consultaId, String emailDentista, String texto) {
        Long dentistaId = dentistas.buscarIdPorEmail(emailDentista).orElseThrow(() -> new RegraNegocioException("Dentista não encontrado."));
        Dentista dentista = dentistas.buscarParaAtualizar(dentistaId).orElseThrow(() -> new RegraNegocioException("Dentista não encontrado."));
        Consulta consulta = consultas.buscarParaAtualizar(consultaId).orElseThrow(() -> new RegraNegocioException("Consulta não encontrada."));
        if (!dentista.isAtivo() || dentista.getUsuario().getPerfil()!=Perfil.DENTISTA || !consulta.getDentista().getId().equals(dentista.getId()))
            throw new RegraNegocioException("Dentista não autorizado.");
        LocalDateTime agora = LocalDateTime.now();
        if (consulta.getStatus()==StatusConsulta.CANCELADA || agora.isBefore(consulta.getDataHora()))
            throw new RegraNegocioException("Consulta indisponível para evolução.");
        if (texto==null || texto.isBlank()) throw new RegraNegocioException("Informe a evolução.");
        EvolucaoClinica resultado = evolucoes.save(new EvolucaoClinica(consulta, dentista, texto.trim(), agora));
        if (consulta.getStatus()==StatusConsulta.AGENDADA) {
            consulta.setStatus(StatusConsulta.REALIZADA);
            consultas.save(consulta);
        }
        return resultado;
    }
    @Transactional(readOnly=true)
    public java.util.List<EvolucaoClinica> historico(Long pacienteId, String emailDentista) {
        Dentista d=dentistas.findByUsuarioEmail(emailDentista).orElseThrow(() -> new RegraNegocioException("Dentista não encontrado."));
        if(!d.isAtivo() || d.getUsuario().getPerfil()!=Perfil.DENTISTA) throw new RegraNegocioException("Acesso não autorizado.");
        return evolucoes.buscarHistorico(pacienteId);
    }
}
