
package portafolio_joelgarcia.demo.controller;

import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;

import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import portafolio_joelgarcia.demo.domain.Usuario;
import portafolio_joelgarcia.demo.service.UsuarioService;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public UsuarioController(
            UsuarioService usuarioService,
            MessageSource messageSource) {

        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {

        var usuarios = usuarioService.getUsuarios(false);

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("usuario", new Usuario());

        return "usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid Usuario usuario,
            BindingResult resultado,
            @RequestParam(value = "imagenFile", required = false)
            MultipartFile imagenFile,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (resultado.hasErrors()) {

            if (usuario.getIdUsuario() == null) {
                var usuarios = usuarioService.getUsuarios(false);
                model.addAttribute("usuarios", usuarios);
                model.addAttribute("totalUsuarios", usuarios.size());
                return "usuario/listado";
            }

            return "usuario/modifica";
        }

        try {

            usuarioService.save(usuario, imagenFile, true);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    messageSource.getMessage(
                            "mensaje.actualizado",
                            null,
                            Locale.getDefault()));

        } catch (DataIntegrityViolationException
                | IllegalArgumentException
                | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/usuario/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam("idUsuario") Integer idUsuario,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.delete(idUsuario);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    messageSource.getMessage(
                            "mensaje.eliminado",
                            null,
                            Locale.getDefault()));

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    messageSource.getMessage(
                            "usuario.error01",
                            null,
                            Locale.getDefault()));

        } catch (IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    messageSource.getMessage(
                            "usuario.error02",
                            null,
                            Locale.getDefault()));
        }

        return "redirect:/usuario/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(
            @PathVariable("idUsuario") Integer idUsuario,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Usuario> usuario =
                usuarioService.getUsuario(idUsuario);

        if (usuario.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    messageSource.getMessage(
                            "usuario.error01",
                            null,
                            Locale.getDefault()));

            return "redirect:/usuario/listado";
        }

        usuario.get().setPassword("");

        model.addAttribute("usuario", usuario.get());

        return "usuario/modifica";
    }
}
