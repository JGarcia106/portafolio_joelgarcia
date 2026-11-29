
package portafolio_joelgarcia.demo.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarClave {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String clave = "pato789";

        System.out.println(encoder.encode(clave));
    }
}
