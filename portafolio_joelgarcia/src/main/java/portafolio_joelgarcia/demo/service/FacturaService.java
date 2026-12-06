
package portafolio_joelgarcia.demo.service;

import portafolio_joelgarcia.demo.domain.Factura;
import portafolio_joelgarcia.demo.repository.FacturaRepository;

import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;

    public FacturaService(FacturaRepository facturaRepository) {
        this.facturaRepository = facturaRepository;
    }

    @Transactional(readOnly = true)
    public Factura getFacturaConVentas(Integer idFactura) {

        Factura factura = facturaRepository.findFacturaConVentas(idFactura);

        if (factura == null) {
            throw new NoSuchElementException(
                    "Factura con ID " + idFactura + " no encontrada."
            );
        }

        return factura;
    }
}
