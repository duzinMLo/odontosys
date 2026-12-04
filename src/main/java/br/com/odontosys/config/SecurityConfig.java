package br.com.odontosys.config;
import br.com.odontosys.service.UsuarioService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;
@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, UsuarioService usuarios) throws Exception {
        http.authorizeHttpRequests(a -> a
            .requestMatchers("/login", "/error", "/css/**", "/js/**", "/images/**").permitAll()
            .requestMatchers("/recepcao/**").hasRole("RECEPCIONISTA")
            .requestMatchers("/clinica/**").hasRole("DENTISTA")
            .requestMatchers("/", "/pacientes/**", "/agenda/**").hasAnyRole("RECEPCIONISTA", "DENTISTA")
            .anyRequest().denyAll())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout"));
        http.addFilterBefore(new OncePerRequestFilter() {
            @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
                Authentication auth=SecurityContextHolder.getContext().getAuthentication();
                if(auth!=null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken) && !usuarios.ativo(auth.getName())) {
                    new SecurityContextLogoutHandler().logout(req,res,auth);
                    res.sendRedirect(req.getContextPath()+"/login?error"); return;
                }
                chain.doFilter(req,res);
            }
        }, AuthorizationFilter.class);
        return http.build();
    }
}
