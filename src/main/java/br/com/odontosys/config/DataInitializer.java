package br.com.odontosys.config;
import br.com.odontosys.model.*;
import br.com.odontosys.repository.UsuarioRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Locale;
@Configuration
@Profile("!test")
public class DataInitializer {
    @Bean ApplicationRunner inicializarRecepcionista(UsuarioRepository usuarios, PasswordEncoder encoder, Environment env) {
        return args -> {
            String email=env.getProperty("ODONTO_ADMIN_EMAIL", "").trim().toLowerCase(Locale.ROOT);
            String senha=env.getProperty("ODONTO_ADMIN_PASSWORD", "");
            if(email.isBlank() && senha.isBlank()) return;
            if(email.isBlank() || senha.length()<8 || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)
                throw new IllegalArgumentException("Configure e-mail e senha inicial de 8 a 72 bytes.");
            if(!usuarios.existsByEmailIgnoreCase(email)) usuarios.save(new Usuario(email,encoder.encode(senha),Perfil.RECEPCIONISTA));
            else if(usuarios.findByEmailIgnoreCase(email).orElseThrow().getPerfil()!=Perfil.RECEPCIONISTA)
                throw new IllegalStateException("E-mail inicial pertence a outro perfil.");
        };
    }
}
