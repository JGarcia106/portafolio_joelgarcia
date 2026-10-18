
package portafolio_joelgarcia.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import portafolio_joelgarcia.demo.domain.Producto;
import portafolio_joelgarcia.demo.service.ProductoService;
import portafolio_joelgarcia.demo.service.CategoriaService;

@Controller
@RequestMapping("/producto")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping("/listado")
    public String listado(Model model) {

        var productos = productoService.getProductos(false);
        var categorias = categoriaService.getCategorias(false);

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categorias);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("producto", new Producto());

        return "producto/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("producto", new Producto());
        model.addAttribute(
                "categorias",
                categoriaService.getCategorias(false)
        );

        return "producto/modifica";
    }

    @GetMapping("/modificar/{idProducto}")
    public String modificar(
            @PathVariable Integer idProducto,
            Model model) {

        var producto = productoService.getProducto(idProducto);

        if (producto.isEmpty()) {
            return "redirect:/producto/listado";
        }

        model.addAttribute("producto", producto.get());
        model.addAttribute(
                "categorias",
                categoriaService.getCategorias(false)
        );

        return "producto/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(
            Producto producto,
            @RequestParam(
                    value = "imagenFile",
                    required = false
            ) MultipartFile imagenFile,
            RedirectAttributes redirectAttributes) {

        productoService.save(producto, imagenFile);

        redirectAttributes.addFlashAttribute(
                "todoOk",
                "El producto se ha guardado correctamente."
        );

        return "redirect:/producto/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam Integer idProducto,
            RedirectAttributes redirectAttributes) {

        productoService.delete(idProducto);

        redirectAttributes.addFlashAttribute(
                "todoOk",
                "El producto se ha eliminado correctamente."
        );

        return "redirect:/producto/listado";
    }
}
