package portafolio_joelgarcia.demo.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import portafolio_joelgarcia.demo.domain.Constante;

@Repository
public interface ConstanteRepository
        extends JpaRepository<Constante, Integer> {

    Optional<Constante> findByAtributo(String atributo);
}