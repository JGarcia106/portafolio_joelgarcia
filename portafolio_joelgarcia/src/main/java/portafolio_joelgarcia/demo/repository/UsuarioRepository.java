package portafolio_joelgarcia.demo.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import portafolio_joelgarcia.demo.domain.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsername(String username);
}
