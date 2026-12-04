package br.com.odontosys.service;
import br.com.odontosys.model.*;
import br.com.odontosys.repository.*;
import br.com.odontosys.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
public class ConsultaService {
    private final ConsultaRepository consultas; private final DentistaRepository dentistas; private final PacienteRepository pacientes;
    public ConsultaService(ConsultaRepository c,DentistaRepository d,PacienteRepository p){consultas=c;dentistas=d;pacientes=p;}
    private void validarHorario(LocalDateTime h){
        if(h==null || !h.isAfter(LocalDateTime.now()) || h.getDayOfWeek().getValue()>5 || h.toLocalTime().isBefore(LocalTime.of(8,0)) || h.toLocalTime().isAfter(LocalTime.of(17,30)) || h.getMinute()%30!=0 || h.getSecond()!=0 || h.getNano()!=0) throw new RegraNegocioException("Escolha um horário futuro de segunda a sexta, das 08h às 17h30, em blocos de 30 minutos.");
    }
    private Dentista bloquearDentista(Long id){return dentistas.buscarParaAtualizar(id).orElseThrow(() -> new RegraNegocioException("Dentista não encontrado."));}
    private Consulta bloquearConsulta(Long id){return consultas.buscarParaAtualizar(id).orElseThrow(() -> new RegraNegocioException("Consulta não encontrada."));}
    @Transactional public Consulta agendar(Long pacienteId,Long dentistaId,LocalDateTime horario){
        Dentista d=bloquearDentista(dentistaId); validarHorario(horario);
        if(!d.isAtivo()) throw new RegraNegocioException("Dentista inativo.");
        Paciente p=pacientes.findById(pacienteId).orElseThrow(() -> new RegraNegocioException("Paciente não encontrado."));
        if(consultas.existsByDentistaIdAndDataHoraAndStatus(dentistaId,horario,StatusConsulta.AGENDADA)) throw new RegraNegocioException("Horário ocupado.");
        return consultas.saveAndFlush(new Consulta(p,d,horario,StatusConsulta.AGENDADA));
    }
    @Transactional public void reagendar(Long id,LocalDateTime horario){
        Long dentistaId=consultas.buscarDentistaId(id).orElseThrow(() -> new RegraNegocioException("Consulta não encontrada."));
        Dentista d=bloquearDentista(dentistaId); Consulta c=bloquearConsulta(id); validarHorario(horario);
        if(c.getStatus()!=StatusConsulta.AGENDADA || !d.isAtivo()) throw new RegraNegocioException("Consulta indisponível para reagendamento.");
        if(consultas.existsByDentistaIdAndDataHoraAndStatusAndIdNot(dentistaId,horario,StatusConsulta.AGENDADA,id)) throw new RegraNegocioException("Horário ocupado.");
        c.setDataHora(horario); consultas.flush();
    }
    @Transactional public void cancelar(Long id){
        Consulta c=bloquearConsulta(id);
        if(c.getStatus()!=StatusConsulta.AGENDADA) throw new RegraNegocioException("Somente consultas agendadas podem ser canceladas.");
        c.setStatus(StatusConsulta.CANCELADA);
    }
    @Transactional(readOnly=true) public List<Consulta> listar(){return consultas.findAllByOrderByDataHoraAscIdAsc();}
    @Transactional(readOnly=true) public List<Consulta> listarDoDentista(Long id){return consultas.findByDentistaIdOrderByDataHoraAscIdAsc(id);}
    @Transactional(readOnly=true) public Consulta buscar(Long id){return consultas.buscarDetalhes(id).orElseThrow(() -> new RegraNegocioException("Consulta não encontrada."));}
    @Transactional(readOnly=true) public Consulta buscarDoDentista(Long id,Long dentistaId){Consulta c=buscar(id); if(!c.getDentista().getId().equals(dentistaId)) throw new RegraNegocioException("Consulta não encontrada.");return c;}
}
