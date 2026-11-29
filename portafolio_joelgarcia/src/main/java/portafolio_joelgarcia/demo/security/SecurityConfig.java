
package portafolio_joelgarcia.demo.security;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import portafolio_joelgarcia.demo.domain.Ruta;
import portafolio_joelgarcia.demo.service.RutaService;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Lazy RutaService rutaService) throws Exception {

        var rutas = rutaService.getRutas();

        Map<String, Set<String>> rolesPorRuta = new LinkedHashMap<>();
        Set<String> rutasPublicas = new LinkedHashSet<>();

        for (Ruta ruta : rutas) {

            if (ruta.isRequiereRol()) {

                rolesPorRuta
                        .computeIfAbsent(ruta.getRuta(),
                                key -> new LinkedHashSet<>())
                        .add(ruta.getRol().getRol());

            } else {

                rutasPublicas.add(ruta.getRuta());

            }
        }

        http.authorizeHttpRequests(requests -> {

            for (String ruta : rutasPublicas) {
                requests.requestMatchers(ruta).permitAll();
            }

            for (Map.Entry<String, Set<String>> entrada
                    : rolesPorRuta.entrySet()) {

                String[] roles = entrada.getValue()
                        .toArray(new String[0]);

                requests.requestMatchers(entrada.getKey())
                        .hasAnyRole(roles);
            }

            requests.anyRequest().authenticated();
        });

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        );

        http.exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/403")
        );

        http.sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
