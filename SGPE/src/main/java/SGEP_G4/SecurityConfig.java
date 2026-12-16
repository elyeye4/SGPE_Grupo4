package SGEP_G4;

import SGEP_G4.domain.Usuario;
import SGEP_G4.service.UsuarioService;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.web.servlet.LocaleResolver;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            LocaleResolver localeResolver, UsuarioService usuarioService) throws Exception {
        var inicioExitoso = new SavedRequestAwareAuthenticationSuccessHandler();
        inicioExitoso.setDefaultTargetUrl("/");
        inicioExitoso.setAlwaysUseDefaultTargetUrl(true);

        http
                .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(HttpMethod.POST, "/idioma").permitAll()
                .requestMatchers(
                        "/login",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/webjars/**")
                .permitAll()
                // Registrar/editar equipos (HU16, HU17) y aprobar préstamos (HU18)
                .requestMatchers(
                        "/equipo/nuevo",
                        "/equipo/modificar/**",
                        "/equipo/guardar",
                        "/prestamo/**")
                .hasRole("ADMIN")
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler((request, response, autenticacion) -> {
                    usuarioService.getUsuarioPorUsername(autenticacion.getName())
                            .map(Usuario::getIdioma)
                            .map(Locale::forLanguageTag)
                            .ifPresent(idioma -> localeResolver.setLocale(request, response, idioma));
                    inicioExitoso.onAuthenticationSuccess(request, response, autenticacion);
                })
                .failureUrl("/login?error")
                .permitAll()
                )
                .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
                );

        return http.build();
    }
}
