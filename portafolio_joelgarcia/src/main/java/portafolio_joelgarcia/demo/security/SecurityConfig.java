package portafolio_joelgarcia.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/index",
                    "/login",
                    "/403",
                    "/errores/**",
                    "/carrito/**",
                    "/registro/**",
                    "/fav/**",
                    "/js/**",
                    "/css/**",
                    "/webjars/**"
                ).permitAll()

                .requestMatchers(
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
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/producto/listado",
                    "/categoria/listado",
                    "/pruebas/**",
                    "/reportes/**"
                ).hasRole("VENDEDOR")

                .requestMatchers(
                    "/paypal/**",
                    "/facturar/carrito"
                ).hasRole("USER")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .permitAll()
            );

        return http.build();
    }
}
