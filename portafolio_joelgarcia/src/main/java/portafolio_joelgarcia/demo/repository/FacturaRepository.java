
package portafolio_joelgarcia.demo.repository;

import portafolio_joelgarcia.demo.domain.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FacturaRepository extends JpaRepository<Factura, Integer> {

    @Query("""
        SELECT f
        FROM Factura f
        JOIN FETCH f.usuario
        LEFT JOIN FETCH f.ventas v
        LEFT JOIN FETCH v.producto
        WHERE f.idFactura = :idFactura
        """)
    Factura findFacturaConVentas(@Param("idFactura") Integer idFactura);
}
