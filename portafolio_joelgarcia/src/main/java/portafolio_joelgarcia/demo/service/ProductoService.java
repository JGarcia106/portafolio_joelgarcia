
package portafolio_joelgarcia.demo.service;

import java.util.List;
import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;
import portafolio_joelgarcia.demo.domain.Producto;

public interface ProductoService {

    public List<Producto> getProductos(boolean activos);

    public Optional<Producto> getProducto(Integer idProducto);

    public void save(Producto producto, MultipartFile imagenFile);

    public void delete(Integer idProducto);

}
