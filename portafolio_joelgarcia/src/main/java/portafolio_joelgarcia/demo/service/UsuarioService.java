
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
        return usuarioRepository.findByUsernameAndPassword(username, password);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsernameOCorreo(
            String username, String correo) {
        return usuarioRepository.findByUsernameOrCorreo(username, correo);
    }

    @Transactional(readOnly = true)
    public boolean existeUsuarioPorUsernameOCorreo(
            String username, String correo) {
        return usuarioRepository.existsByUsernameOrCorreo(username, correo);
    }

    @Transactional
    public void save(
            Usuario usuario,
            MultipartFile imagenFile,
            boolean encriptaClave) {

        Integer idUsuario = usuario.getIdUsuario();

        Optional<Usuario> usuarioPorUsername =
                usuarioRepository.findByUsername(usuario.getUsername());

        if (usuarioPorUsername.isPresent()
                && !usuarioPorUsername.get().getIdUsuario().equals(idUsuario)) {
            throw new DataIntegrityViolationException(
                    "El nombre de usuario ya está en uso.");
        }

        Optional<Usuario> usuarioPorCorreo =
                usuarioRepository.findByUsernameOrCorreo(null, usuario.getCorreo());

        if (usuarioPorCorreo.isPresent()
                && !usuarioPorCorreo.get().getIdUsuario().equals(idUsuario)) {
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
                        passwordEncoder.encode(usuario.getPassword()));
            }

            if (usuario.getRoles() == null) {
                usuario.setRoles(new ArrayList<>());
            }

            asignarRol = true;

        } else {

            if (usuario.getPassword() == null
                    || usuario.getPassword().isBlank()) {

                Usuario usuarioExistente = usuarioRepository.findById(idUsuario)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Usuario no encontrado."));

                usuario.setPassword(usuarioExistente.getPassword());

            } else if (encriptaClave) {

                usuario.setPassword(
                        passwordEncoder.encode(usuario.getPassword()));
            }
        }

        usuario = usuarioRepository.save(usuario);

        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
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
            asignarRolPorUsername(usuario.getUsername(), "USER");
        }
    }

    @Transactional
    public void delete(Integer idUsuario) {

        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException(
                    "El usuario con ID " + idUsuario + " no existe.");
        }

        try {
            usuarioRepository.deleteById(idUsuario);

        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "No se puede eliminar el usuario. Tiene datos asociados.", e);
        }
    }

    @Transactional
    public Usuario asignarRolPorUsername(String username, String rolStr) {

        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        "Usuario no encontrado: " + username));

        Rol rol = rolRepository.findByRol(rolStr)
                .orElseThrow(() -> new RuntimeException(
                        "Rol no encontrado: " + rolStr));

        if (usuario.getRoles() == null) {
            usuario.setRoles(new ArrayList<>());
        }

        if (!usuario.getRoles().contains(rol)) {
            usuario.getRoles().add(rol);
        }

        return usuarioRepository.save(usuario);
    }
}
