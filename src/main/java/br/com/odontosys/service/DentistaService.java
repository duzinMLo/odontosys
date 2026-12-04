package br.com.odontosys.service;
import br.com.odontosys.model.*;
import br.com.odontosys.repository.*;
import br.com.odontosys.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

import org.springframework.security.crypto.password.PasswordEncoder;
@Service
public class DentistaService {
    private final DentistaRepository dentistas; private final UsuarioRepository usuarios; private final ConsultaRepository consultas; private final PasswordEncoder encoder;
    public DentistaService(DentistaRepository d, UsuarioRepository u, ConsultaRepository c, PasswordEncoder e) {dentistas=d;usuarios=u;consultas=c;encoder=e;}
    @Transactional
    public Dentista cadastrar(String nome,String cro,String email,String senha) {
        if(nome==null || nome.isBlank() || nome.trim().length()>150 || cro==null || cro.isBlank() || cro.trim().length()>30 || email==null || email.length()>150 || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || senha==null || senha.length()<8 || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new RegraNegocioException("Dados do dentista inválidos.");
        email=email.trim().toLowerCase(Locale.ROOT); cro=cro.trim().toUpperCase(Locale.ROOT);
        if(usuarios.existsByEmailIgnoreCase(email) || dentistas.existsByCro(cro)) throw new RegraNegocioException("CRO ou e-mail já cadastrado.");
        Usuario u=usuarios.save(new Usuario(email,encoder.encode(senha),Perfil.DENTISTA));
        return dentistas.saveAndFlush(new Dentista(u,nome.trim(),cro,true));
    }
    @Transactional(readOnly=true) public List<Dentista> listar() {return dentistas.findAllByOrderByNomeAsc();}
    @Transactional(readOnly=true) public List<Dentista> listarAtivos() {return dentistas.findByAtivoTrueOrderByNomeAsc();}
    @Transactional public void alterarSituacao(Long id, boolean ativo) {
        Dentista d=dentistas.buscarParaAtualizar(id).orElseThrow(() -> new RegraNegocioException("Dentista não encontrado."));
        if(!ativo && consultas.existsByDentistaIdAndStatusAndDataHoraAfter(id,StatusConsulta.AGENDADA,LocalDateTime.now())) throw new RegraNegocioException("Dentista possui consultas futuras agendadas.");
        d.setAtivo(ativo);
    }
}
