
package portafolio_joelgarcia.demo.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class Item implements Serializable {

    private Producto producto;
    private Integer cantidad;
    private BigDecimal precioHistorico;

    public BigDecimal getSubTotal() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }
}
