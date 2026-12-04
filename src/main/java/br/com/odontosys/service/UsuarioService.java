package br.com.odontosys.service;
import br.com.odontosys.model.*;
import br.com.odontosys.repository.*;
import br.com.odontosys.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

import org.springframework.security.core.userdetails.*;
@Service
public class UsuarioService implements UserDetailsService {
    private final UsuarioRepository usuarios;
    private final DentistaRepository dentistas;
    public UsuarioService(UsuarioRepository usuarios, DentistaRepository dentistas) { this.usuarios=usuarios; this.dentistas=dentistas; }
    @Override @Transactional(readOnly=true)
    public UserDetails loadUserByUsername(String email) {
        Usuario u=usuarios.findByEmailIgnoreCase(email.trim()).orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas"));
        boolean ativo=u.getPerfil()==Perfil.RECEPCIONISTA || dentistas.findByUsuarioId(u.getId()).map(Dentista::isAtivo).orElse(false);
        return User.withUsername(u.getEmail()).password(u.getSenhaHash()).roles(u.getPerfil().name()).disabled(!ativo).build();
    }
    @Transactional(readOnly=true)
    public boolean ativo(String email) { try { return loadUserByUsername(email).isEnabled(); } catch (UsernameNotFoundException e) { return false; } }
    @Transactional(readOnly=true)
    public Long dentistaId(String email) {
        Usuario u=usuarios.findByEmailIgnoreCase(email).orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
        if(u.getPerfil()!=Perfil.DENTISTA) throw new RegraNegocioException("Acesso não autorizado.");
        return dentistas.findByUsuarioId(u.getId()).filter(Dentista::isAtivo).orElseThrow(() -> new RegraNegocioException("Dentista inativo.")).getId();
    }
}
