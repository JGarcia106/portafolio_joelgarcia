
package portafolio_joelgarcia.demo.controller;

import jakarta.mail.MessagingException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;

import portafolio_joelgarcia.demo.domain.Usuario;
import portafolio_joelgarcia.demo.service.RegistroService;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping("/nuevo")
    public String nuevo() {
        return "registro/nuevo";
    }

    @GetMapping("/recordar")
    public String recordar() {
        return "registro/recordar";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(
            Usuario usuario,
            Model model) throws Exception, MessagingException {

        registroService.crearUsuario(model, usuario);

        return "registro/salida";
    }

    @GetMapping("/activacion/{usuario}/{id}")
    public String activar(
            @PathVariable String usuario,
            @PathVariable String id,
            Model model) {

        registroService.activar(model, usuario, id);

        if (model.containsAttribute("usuario")) {
            return "registro/activa";
        }

        return "registro/salida";
    }

    @PostMapping("/activar")
    public String activar(
            Usuario usuario,
            MultipartFile imagenFile) throws Exception {

        registroService.activar(usuario, imagenFile);

        return "redirect:/";
    }

    @PostMapping("/recordarUsuario")
    public String recordarUsuario(
            Usuario usuario,
            Model model) throws Exception, MessagingException {

        registroService.recordarUsuario(model, usuario);

        return "registro/salida";
    }
}
