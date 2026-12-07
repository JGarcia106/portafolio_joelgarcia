package portafolio_joelgarcia.demo.service;

import jakarta.mail.MessagingException;
import java.util.Locale;
import java.util.Optional;
import java.security.SecureRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import portafolio_joelgarcia.demo.domain.Usuario;
import portafolio_joelgarcia.demo.domain.Constante;

@Service
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;
    private final ConstanteService constanteService;

    @Value("${servidor.http:http://localhost}")
    private String servidorPredeterminado;

    public RegistroService(
            CorreoService correoService,
            UsuarioService usuarioService,
            MessageSource messageSource,
            ConstanteService constanteService) {

        this.correoService = correoService;
        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
        this.constanteService = constanteService;
    }

    private String obtenerServidor() {

        return constanteService.findByAtributo("servidor.http")
                .map(Constante::getValor)
                .filter(valor -> !valor.isBlank())
                .orElse(servidorPredeterminado);
    }

    public void activar(Model model, String username, String clave) {

        Optional<Usuario> usuario =
                usuarioService.getUsuarioPorUsernameYPassword(
                        username, clave);

        if (usuario.isPresent()) {

            model.addAttribute("usuario", usuario.get());

        } else {

            model.addAttribute("titulo",
                    messageSource.getMessage(
                            "registro.activar",
                            null,
                            Locale.getDefault()));

            model.addAttribute("mensaje",
                    messageSource.getMessage(
                            "registro.activar.error",
                            null,
                            Locale.getDefault()));
        }
    }

    public void activar(Usuario usuario, MultipartFile imagenFile)
            throws Exception {

        usuario.setActivo(true);

        usuarioService.save(usuario, imagenFile, true);
    }

    public void crearUsuario(Model model, Usuario usuario)
            throws Exception, MessagingException {

        String clave = demeClave();

        usuario.setPassword(clave);
        usuario.setActivo(false);

        usuarioService.save(usuario, null, false);

        String asunto = messageSource.getMessage(
                "registro.mensaje.activacion",
                null,
                Locale.getDefault());

        String contenido = messageSource.getMessage(
                "registro.correo.activar",
                null,
                Locale.getDefault());

        contenido = String.format(
                contenido,
                usuario.getNombre(),
                usuario.getApellidos(),
                obtenerServidor(),
                usuario.getUsername(),
                clave);

        correoService.enviarCorreoHtml(
                usuario.getCorreo(),
                asunto,
                contenido);

        model.addAttribute("titulo", asunto);

        model.addAttribute("mensaje",
                String.format(
                        messageSource.getMessage(
                                "registro.mensaje.activacion.ok",
                                null,
                                Locale.getDefault()),
                        usuario.getCorreo()));
    }

    public void recordarUsuario(Model model, Usuario usuario)
            throws Exception, MessagingException {

        Optional<Usuario> resultado =
                usuarioService.getUsuarioPorUsernameOCorreo(
                        usuario.getUsername(),
                        usuario.getCorreo());

        if (resultado.isEmpty()) {

            model.addAttribute("titulo",
                    messageSource.getMessage(
                            "registro.recordar.us",
                            null,
                            Locale.getDefault()));

            model.addAttribute("mensaje",
                    messageSource.getMessage(
                            "registro.activar.error",
                            null,
                            Locale.getDefault()));

            return;
        }

        Usuario usuarioEncontrado = resultado.get();

        String clave = demeClave();

        usuarioEncontrado.setPassword(clave);
        usuarioEncontrado.setActivo(false);

        usuarioService.save(usuarioEncontrado, null, false);

        String asunto = messageSource.getMessage(
                "registro.mensaje.recordar",
                null,
                Locale.getDefault());

        String contenido = messageSource.getMessage(
                "registro.correo.recordar",
                null,
                Locale.getDefault());

        contenido = String.format(
                contenido,
                usuarioEncontrado.getNombre(),
                usuarioEncontrado.getApellidos(),
                obtenerServidor(),
                usuarioEncontrado.getUsername(),
                clave);

        correoService.enviarCorreoHtml(
                usuarioEncontrado.getCorreo(),
                asunto,
                contenido);

        model.addAttribute("titulo", asunto);

        model.addAttribute("mensaje",
                String.format(
                        messageSource.getMessage(
                                "registro.mensaje.recordar.ok",
                                null,
                                Locale.getDefault()),
                        usuarioEncontrado.getCorreo()));
    }

    private String demeClave() {

        String caracteres =
                "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                + "abcdefghijklmnopqrstuvwxyz"
                + "0123456789";

        SecureRandom random = new SecureRandom();

        StringBuilder clave = new StringBuilder();

        for (int i = 0; i < 40; i++) {

            int posicion = random.nextInt(caracteres.length());

            clave.append(caracteres.charAt(posicion));
        }

        return clave.toString();
    }
}