package portafolio_joelgarcia.demo.controller;

import java.util.Locale;
import java.util.NoSuchElementException;

import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import portafolio_joelgarcia.demo.domain.Constante;
import portafolio_joelgarcia.demo.service.ConstanteService;

@Controller
@RequestMapping("/constante")
public class ConstanteController {

    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    public ConstanteController(
            ConstanteService constanteService,
            MessageSource messageSource) {

        this.constanteService = constanteService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {

        var constantes = constanteService.getConstantes();

        model.addAttribute("constantes", constantes);
        model.addAttribute("totalConstantes", constantes.size());
        model.addAttribute("constante", new Constante());

        return "constante/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("constante", new Constante());

        return "constante/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(
            Constante constante,
            RedirectAttributes redirectAttributes) {

        try {

            constanteService.save(constante);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    messageSource.getMessage(
                            "mensaje.actualizado",
                            null,
                            Locale.getDefault()));

        } catch (IllegalArgumentException
                | NoSuchElementException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo guardar la constante. "
                    + "Verifique los datos ingresados.");
        }

        return "redirect:/constante/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam("idConstante") Integer idConstante,
            RedirectAttributes redirectAttributes) {

        try {

            constanteService.delete(idConstante);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    messageSource.getMessage(
                            "mensaje.eliminado",
                            null,
                            Locale.getDefault()));

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/constante/listado";
    }

    @GetMapping("/modificar/{idConstante}")
    public String modificar(
            @PathVariable("idConstante") Integer idConstante,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            Constante constante =
                    constanteService.getConstante(idConstante);

            model.addAttribute("constante", constante);

            return "constante/modifica";

        } catch (NoSuchElementException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/constante/listado";
        }
    }
}