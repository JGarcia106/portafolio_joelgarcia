package portafolio_joelgarcia.demo.controller;

import portafolio_joelgarcia.demo.domain.Factura;
import portafolio_joelgarcia.demo.domain.Item;
import portafolio_joelgarcia.demo.domain.Usuario;
import portafolio_joelgarcia.demo.service.CarritoService;
import portafolio_joelgarcia.demo.service.FacturaService;
import portafolio_joelgarcia.demo.service.UsuarioService;

import jakarta.servlet.http.HttpSession;
import java.util.List;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final FacturaService facturaService;

    public CarritoController(
            CarritoService carritoService,
            UsuarioService usuarioService,
            FacturaService facturaService) {

        this.carritoService = carritoService;
        this.usuarioService = usuarioService;
        this.facturaService = facturaService;
    }

    @GetMapping("/carrito/listado")
    public String listado(HttpSession session, Model model) {

        List<Item> carrito = carritoService.obtenerCarrito(session);

        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito",
                carritoService.calcularTotal(carrito));

        return "carrito/listado";
    }

    @PostMapping("/carrito/agregar")
    public ModelAndView agregar(
            @RequestParam("idProducto") Integer idProducto,
            HttpSession session,
            Model model) {

        List<Item> carrito = carritoService.obtenerCarrito(session);

        try {

            carritoService.agregarProducto(carrito, idProducto);
            carritoService.guardarCarrito(session, carrito);

        } catch (RuntimeException e) {

            model.addAttribute("errorMensaje", e.getMessage());
        }

        model.addAttribute("carritoTotal",
                carritoService.calcularTotal(carrito));

        model.addAttribute("listaItems", carrito);

        return new ModelAndView(
                "carrito/fragmentos :: verCarrito",
                model.asMap()
        );
    }

    @PostMapping("/carrito/eliminar/{idProducto}")
    public String eliminarItem(
            @PathVariable("idProducto") Integer idProducto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        List<Item> carrito = carritoService.obtenerCarrito(session);

        carritoService.eliminarItem(carrito, idProducto);
        carritoService.guardarCarrito(session, carrito);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "Producto eliminado del carrito."
        );

        return "redirect:/carrito/listado";
    }

    @GetMapping("/carrito/modificar/{idProducto}")
    public String modificar(
            @PathVariable("idProducto") Integer idProducto,
            HttpSession session,
            Model model) {

        List<Item> carrito = carritoService.obtenerCarrito(session);

        Item item = carritoService.buscarItem(
                carrito, idProducto);

        if (item == null) {
            return "redirect:/carrito/listado";
        }

        model.addAttribute("item", item);

        return "carrito/modifica";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizarCantidad(
            @RequestParam("producto.idProducto") Integer idProducto,
            @RequestParam("cantidad") int cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {

            List<Item> carrito =
                    carritoService.obtenerCarrito(session);

            carritoService.actualizarCantidad(
                    carrito, idProducto, cantidad);

            carritoService.guardarCarrito(session, carrito);

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/carrito/listado";
    }

    @PostMapping("/facturar/carrito")
    public String facturarCarrito(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {

            return "redirect:/login";
        }

        try {

            String username = auth.getName();

            Usuario usuario = usuarioService
                    .getUsuarioPorUsername(username)
                    .orElseThrow(() -> new RuntimeException(
                            "Usuario no encontrado."));

            List<Item> carrito =
                    carritoService.obtenerCarrito(session);

            Factura factura =
                    carritoService.procesarCompra(carrito, usuario);

            carritoService.limpiarCarrito(session);

            redirectAttributes.addAttribute(
                    "idFactura", factura.getIdFactura());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Compra procesada con éxito. Factura Nro: "
                    + factura.getIdFactura()
            );

            return "redirect:/carrito/verFactura";

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/carrito/listado";
        }
    }

    @GetMapping("/carrito/verFactura")
    public String verFactura(
            @RequestParam(value = "idFactura",
                    required = false) Integer idFactura,
            Model model) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {

            return "redirect:/login";
        }

        if (idFactura == null) {
            return "redirect:/";
        }

        Factura factura;

        try {

            factura = facturaService.getFacturaConVentas(idFactura);

        } catch (java.util.NoSuchElementException e) {

            return "redirect:/";
        }

        if (!factura.getUsuario().getUsername()
                .equals(auth.getName())) {

            return "redirect:/";
        }

        model.addAttribute("factura", factura);

        return "carrito/verFactura";
    }
}