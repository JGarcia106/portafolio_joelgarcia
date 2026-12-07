
package portafolio_joelgarcia.demo.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import portafolio_joelgarcia.demo.domain.Rol;
import portafolio_joelgarcia.demo.domain.Usuario;
import portafolio_joelgarcia.demo.repository.RolRepository;
import portafolio_joelgarcia.demo.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final FirebaseStorageService firebaseStorageService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            FirebaseStorageService firebaseStorageService,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.firebaseStorageService = firebaseStorageService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios(boolean activo) {

        if (activo) {
            return usuarioRepository.findByActivoTrue();
        }

        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {

        return usuarioRepository.findById(idUsuario);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {

        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsernameYPassword(
            String username, String password) {

        return usuarioRepository.findByUsernameAndPassword(
                username, password);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsernameOCorreo(
            String username, String correo) {

        return usuarioRepository.findByUsernameOrCorreo(
                username, correo);
    }

    @Transactional(readOnly = true)
    public boolean existeUsuarioPorUsernameOCorreo(
            String username, String correo) {

        return usuarioRepository.existsByUsernameOrCorreo(
                username, correo);
    }

    @Transactional
    public void save(
            Usuario usuario,
            MultipartFile imagenFile,
            boolean encriptaClave) {

        Integer idUsuario = usuario.getIdUsuario();

        Optional<Usuario> usuarioPorUsername =
                usuarioRepository.findByUsername(
                        usuario.getUsername());

        if (usuarioPorUsername.isPresent()
                && !usuarioPorUsername.get()
                        .getIdUsuario().equals(idUsuario)) {

            throw new DataIntegrityViolationException(
                    "El nombre de usuario ya está en uso.");
        }

        Optional<Usuario> usuarioPorCorreo =
                usuarioRepository.findByUsernameOrCorreo(
                        null, usuario.getCorreo());

        if (usuarioPorCorreo.isPresent()
                && !usuarioPorCorreo.get()
                        .getIdUsuario().equals(idUsuario)) {

            throw new DataIntegrityViolationException(
                    "El correo ya está en uso.");
        }

        boolean asignarRol = false;

        if (idUsuario == null) {

            if (usuario.getPassword() == null
                    || usuario.getPassword().isBlank()) {

                throw new IllegalArgumentException(
                        "La contraseña es obligatoria.");
            }

            if (encriptaClave) {

                usuario.setPassword(
                        passwordEncoder.encode(
                                usuario.getPassword()));
            }

            usuario.setRoles(new ArrayList<>());

            asignarRol = true;

        } else {

            Usuario usuarioExistente =
                    usuarioRepository.findById(idUsuario)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Usuario no encontrado."));

            // Conservar los roles actuales del usuario
            usuario.setRoles(
                    new ArrayList<>(usuarioExistente.getRoles()));

            // Conservar la imagen si no se carga otra
            usuario.setRutaImagen(
                    usuarioExistente.getRutaImagen());

            // Conservar la contraseña si no se modifica
            if (usuario.getPassword() == null
                    || usuario.getPassword().isBlank()) {

                usuario.setPassword(
                        usuarioExistente.getPassword());

            } else if (encriptaClave) {

                usuario.setPassword(
                        passwordEncoder.encode(
                                usuario.getPassword()));
            }
        }

        usuario = usuarioRepository.save(usuario);

        if (imagenFile != null && !imagenFile.isEmpty()) {

            try {

                String rutaImagen =
                        firebaseStorageService.uploadImage(
                                imagenFile,
                                "usuario",
                                usuario.getIdUsuario().longValue());

                usuario.setRutaImagen(rutaImagen);

                usuarioRepository.save(usuario);

            } catch (IOException e) {

                throw new IllegalStateException(
                        "No se pudo guardar la imagen del usuario.", e);
            }
        }

        if (asignarRol) {

            asignarRolPorUsername(
                    usuario.getUsername(), "USER");
        }
    }

    @Transactional
    public void delete(Integer idUsuario) {

        if (!usuarioRepository.existsById(idUsuario)) {

            throw new IllegalArgumentException(
                    "El usuario con ID "
                    + idUsuario + " no existe.");
        }

        try {

            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();

        } catch (DataIntegrityViolationException e) {

            throw new IllegalStateException(
                    "No se puede eliminar el usuario. "
                    + "Tiene datos asociados.", e);
        }
    }

    // Asignar un rol a un usuario
    @Transactional
    public Usuario asignarRolPorUsername(
            String username, String rolStr) {

        Usuario usuario =
                usuarioRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado: "
                                        + username));

        Rol rol =
                rolRepository.findByRol(rolStr)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Rol no encontrado: "
                                        + rolStr));

        if (usuario.getRoles() == null) {

            usuario.setRoles(new ArrayList<>());
        }

        boolean existeRol = usuario.getRoles()
                .stream()
                .anyMatch(r ->
                        r.getIdRol().equals(rol.getIdRol()));

        if (!existeRol) {

            usuario.getRoles().add(rol);
        }

        return usuarioRepository.save(usuario);
    }

    // Obtener todos los roles disponibles
    @Transactional(readOnly = true)
    public List<Rol> getRoles() {

        return rolRepository.findAll();
    }

    // Obtener los nombres de los roles disponibles
    @Transactional(readOnly = true)
    public List<String> getRolesNames() {

        return rolRepository.findAll()
                .stream()
                .map(Rol::getRol)
                .toList();
    }

    // Obtener los roles asignados a un usuario
    @Transactional(readOnly = true)
    public List<Rol> getRolesPorUsername(String username) {

        Usuario usuario =
                usuarioRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado: "
                                        + username));

        return new ArrayList<>(usuario.getRoles());
    }

    // Eliminar un rol asignado a un usuario
    @Transactional
    public Usuario eliminarRol(
            String username, Integer idRol) {

        Usuario usuario =
                usuarioRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado: "
                                        + username));

        usuario.getRoles().removeIf(
                rol -> rol.getIdRol().equals(idRol));

        return usuarioRepository.save(usuario);
    }
}
