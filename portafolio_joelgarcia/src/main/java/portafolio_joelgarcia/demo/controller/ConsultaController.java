package portafolio_joelgarcia.demo.controller;

import java.math.BigDecimal;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import portafolio_joelgarcia.demo.service.ProductoService;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    @Autowired
    private ProductoService productoService;

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("productos", Collections.emptyList());
        return "/consultas/listado";
    }

    @PostMapping("/derivada")
    public String consultaDerivada(
            @RequestParam BigDecimal precioInf,
            @RequestParam BigDecimal precioSup,
            Model model) {

        model.addAttribute("productos",
                productoService.consultaDerivada(precioInf, precioSup));

        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);

        return "/consultas/listado";
    }

    @PostMapping("/jpql")
    public String consultaJPQL(
            @RequestParam BigDecimal precioInf,
            @RequestParam BigDecimal precioSup,
            Model model) {

        model.addAttribute("productos",
                productoService.consultaJPQL(precioInf, precioSup));

        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);

        return "/consultas/listado";
    }

    @PostMapping("/sql")
    public String consultaSQL(
            @RequestParam BigDecimal precioInf,
            @RequestParam BigDecimal precioSup,
            Model model) {

        model.addAttribute("productos",
                productoService.consultaSQL(precioInf, precioSup));

        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);

        return "/consultas/listado";
    }
}