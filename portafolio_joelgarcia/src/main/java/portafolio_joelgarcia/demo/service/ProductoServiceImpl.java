package portafolio_joelgarcia.demo.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import portafolio_joelgarcia.demo.domain.Producto;
import portafolio_joelgarcia.demo.repository.ProductoRepository;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private FirebaseStorageService firebaseStorageService;

    @Override
    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activos) {

        var lista = productoRepository.findAll();

        if (activos) {
            lista.removeIf(e -> !e.isActivo());
        }

        return lista;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {

        return productoRepository.findById(idProducto);
    }

    @Override
    @Transactional
    public void save(Producto producto, MultipartFile imagenFile) {

        if (producto.getIdProducto() != null) {

            Optional<Producto> anterior =
                    productoRepository.findById(producto.getIdProducto());

            if (anterior.isPresent()) {
                producto.setRutaImagen(anterior.get().getRutaImagen());
            }
        }

        Producto productoGuardado = productoRepository.save(producto);

        if (imagenFile != null && !imagenFile.isEmpty()) {

            try {

                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile,
                        "producto",
                        productoGuardado.getIdProducto().longValue()
                );

                productoGuardado.setRutaImagen(rutaImagen);

                productoRepository.save(productoGuardado);

            } catch (IOException e) {
                throw new IllegalStateException(
                        "Error al subir la imagen del producto a Firebase",
                        e
                );
            }
        }
    }

    @Override
    @Transactional
    public void delete(Integer idProducto) {

        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException(
                    "El producto con ID " + idProducto + " no existe."
            );
        }

        productoRepository.deleteById(idProducto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> consultaDerivada(
            BigDecimal precioInf, BigDecimal precioSup) {

        return productoRepository.findByPrecioBetweenOrderByPrecioAsc(
                precioInf, precioSup);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> consultaJPQL(
            BigDecimal precioInf, BigDecimal precioSup) {

        return productoRepository.consultaJPQL(precioInf, precioSup);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> consultaSQL(
            BigDecimal precioInf, BigDecimal precioSup) {

        return productoRepository.consultaSQL(precioInf, precioSup);
    }
}