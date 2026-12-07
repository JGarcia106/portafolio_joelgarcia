
package portafolio_joelgarcia.demo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import portafolio_joelgarcia.demo.domain.Rol;
import portafolio_joelgarcia.demo.domain.Usuario;
import portafolio_joelgarcia.demo.service.UsuarioService;

@Controller
@RequestMapping("/usuario_role")
public class UsuarioRolController {

    private final UsuarioService usuarioService;

    public UsuarioRolController(
            UsuarioService usuarioService) {

        this.usuarioService = usuarioService;
    }

    // Mostrar la pagina de mantenimiento de roles
    @GetMapping("/mantenimiento")
    public String mantenimiento(
            @RequestParam(value = "username",
                    required = false) String username,
            Model model) {

        model.addAttribute("username", username);

        if (username != null && !username.isBlank()) {

            cargarUsuario(username, model);
        }

        return "usuario_rol/mantenimiento";
    }

    // Buscar un usuario por su nombre
    @GetMapping("/buscar")
    public String buscar(
            @RequestParam("username") String username,
            Model model) {

        model.addAttribute("username", username);

        cargarUsuario(username, model);

        return "usuario_rol/mantenimiento";
    }

    // Asignar un rol al usuario
    @PostMapping("/asignar")
    public String asignar(
            @RequestParam("username") String username,
            @RequestParam("rol") String rol,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.asignarRolPorUsername(
                    username, rol);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Rol asignado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        redirectAttributes.addAttribute(
                "username", username);

        return "redirect:/usuario_role/mantenimiento";
    }

    // Eliminar un rol del usuario
    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam("username") String username,
            @RequestParam("idRol") Integer idRol,
            java.security.Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            // Evitar que el administrador elimine
            // su propio permiso de administracion
            boolean eliminaAdmin =
                    usuarioService.getRolesPorUsername(username)
                            .stream()
                            .anyMatch(rol ->
                                    rol.getIdRol().equals(idRol)
                                    && "ADMIN".equals(rol.getRol()));

            if (principal != null
                    && principal.getName().equals(username)
                    && eliminaAdmin) {

                throw new IllegalArgumentException(
                        "No puede eliminar su propio rol ADMIN.");
            }

            usuarioService.eliminarRol(username, idRol);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Rol eliminado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        redirectAttributes.addAttribute(
                "username", username);

        return "redirect:/usuario_role/mantenimiento";
    }

    // Cargar los datos y roles del usuario
    private void cargarUsuario(
            String username, Model model) {

        Optional<Usuario> resultado =
                usuarioService.getUsuarioPorUsername(username);

        if (resultado.isEmpty()) {

            model.addAttribute(
                    "error",
                    "No se encontró el usuario: " + username);

            return;
        }

        Usuario usuario = resultado.get();

        List<Rol> rolesAsignados =
                usuarioService.getRolesPorUsername(username);

        List<Rol> todosRoles =
                usuarioService.getRoles();

        List<Rol> rolesDisponibles = todosRoles
                .stream()
                .filter(rol -> rolesAsignados.stream()
                        .noneMatch(asignado ->
                                asignado.getIdRol()
                                        .equals(rol.getIdRol())))
                .toList();

        model.addAttribute("usuario", usuario);

        model.addAttribute(
                "rolesAsignados", rolesAsignados);

        model.addAttribute(
                "rolesDisponibles", rolesDisponibles);
    }
}
