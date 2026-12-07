
    package portafolio_joelgarcia.demo.service;

    import jakarta.servlet.http.HttpSession;
    import java.util.stream.Collectors;
    import org.springframework.security.core.authority.SimpleGrantedAuthority;
    import org.springframework.security.core.userdetails.User;
    import org.springframework.security.core.userdetails.UserDetails;
    import org.springframework.security.core.userdetails.UserDetailsService;
    import org.springframework.security.core.userdetails.UsernameNotFoundException;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;
    import portafolio_joelgarcia.demo.domain.Usuario;
    import portafolio_joelgarcia.demo.repository.UsuarioRepository;

    @Service
    public class UsuarioDetailsService implements UserDetailsService {

        private final UsuarioRepository usuarioRepository;
        private final HttpSession session;

        public UsuarioDetailsService(
                UsuarioRepository usuarioRepository,
                HttpSession session) {

            this.usuarioRepository = usuarioRepository;
            this.session = session;
        }

        @Override
        @Transactional(readOnly = true)
        public UserDetails loadUserByUsername(String username)
                throws UsernameNotFoundException {

            Usuario usuario = usuarioRepository.findByUsernameAndActivoTrue(username)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "No se encontró el usuario: " + username
                    ));

            session.removeAttribute("imagenUsuario");
            session.setAttribute("imagenUsuario", usuario.getRutaImagen());

            var roles = usuario.getRoles()
                    .stream()
                    .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getRol()))
                    .collect(Collectors.toSet());

            return new User(
                    usuario.getUsername(),
                    usuario.getPassword(),
                    roles
            );
        }
    }
