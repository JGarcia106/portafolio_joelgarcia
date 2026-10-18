
package portafolio_joelgarcia.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import portafolio_joelgarcia.demo.domain.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

}
