package portafolio_joelgarcia.demo.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarClave {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String clave = "pato123";

        String claveEncriptada = encoder.encode(clave);

        System.out.println("Contraseña BCrypt:");
        System.out.println(claveEncriptada);
    }
}
