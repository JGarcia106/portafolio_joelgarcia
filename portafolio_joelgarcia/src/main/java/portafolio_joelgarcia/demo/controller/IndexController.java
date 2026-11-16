
package portafolio_joelgarcia.demo.controller;

import portafolio_joelgarcia.demo.domain.Categoria;
import portafolio_joelgarcia.demo.service.CategoriaService;
import portafolio_joelgarcia.demo.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class IndexController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public IndexController(ProductoService productoService,
            CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String cargarPaginaInicio(Model model) {
        var lista = productoService.getProductos(true);
        model.addAttribute("productos", lista);

        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login/login";
    }

    @GetMapping("/consultas/{idCategoria}")
    public String listado(@PathVariable("idCategoria") Long idCategoria,
            Model model) {

        model.addAttribute("idCategoriaActual", idCategoria);

        Categoria categoriaBuscada = new Categoria();
        categoriaBuscada.setIdCategoria(idCategoria);

        Categoria categoria = categoriaService.getCategoria(categoriaBuscada);

        if (categoria == null) {
            model.addAttribute("productos", java.util.Collections.emptyList());
        } else {
            model.addAttribute("productos", categoria.getProductos());
        }

        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        return "index";
    }
}
