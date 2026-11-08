package portafolio_joelgarcia.demo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;
import portafolio_joelgarcia.demo.domain.Producto;

public interface ProductoService {

    public List<Producto> getProductos(boolean activos);

    public Optional<Producto> getProducto(Integer idProducto);

    public void save(Producto producto, MultipartFile imagenFile);

    public void delete(Integer idProducto);

    public List<Producto> consultaDerivada(
            BigDecimal precioInf, BigDecimal precioSup);

    public List<Producto> consultaJPQL(
            BigDecimal precioInf, BigDecimal precioSup);

    public List<Producto> consultaSQL(
            BigDecimal precioInf, BigDecimal precioSup);

}