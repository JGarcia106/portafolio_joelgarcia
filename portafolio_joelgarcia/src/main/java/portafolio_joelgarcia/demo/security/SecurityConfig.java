
package portafolio_joelgarcia.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    public static final String[] PUBLIC_URLS = {
        "/", "/index", "/login", "/403",
        "/errores/**", "/consultas/**",
        "/registro/**", "/fav/**", "/js/**",
        "/css/**", "/webjars/**"
    };

    public static final String[] ADMIN_URLS = {
        "/producto/nuevo",
        "/producto/guardar",
        "/producto/modificar/**",
        "/producto/eliminar/**",
        "/categoria/nuevo",
        "/categoria/guardar",
        "/categoria/modificar/**",
        "/categoria/eliminar/**",
        "/usuario/**",
        "/constante/**",
        "/role/**",
        "/usuario_role/**",
        "/ruta/**"
    };

    public static final String[] ADMIN_OR_VENDEDOR_URLS = {
        "/producto/listado",
        "/categoria/listado",
        "/pruebas/**",
        "/reportes/**"
    };

    public static final String[] USUARIO_URLS = {
        "/carrito/**",
        "/paypal/**",
        "/facturar/carrito"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_URLS).permitAll()
                .requestMatchers(ADMIN_URLS).hasRole("ADMIN")
                .requestMatchers(ADMIN_OR_VENDEDOR_URLS)
                    .hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers(USUARIO_URLS).hasRole("USER")
                .anyRequest().authenticated()
        )
        .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        )
        .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        )
        .exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/403")
        )
        .sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );

        return http.build();
    }
}
