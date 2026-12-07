package portafolio_joelgarcia.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portafolio_joelgarcia.demo.domain.Constante;
import portafolio_joelgarcia.demo.repository.ConstanteRepository;

@Service
public class ConstanteService {

    private final ConstanteRepository constanteRepository;

    public ConstanteService(
            ConstanteRepository constanteRepository) {

        this.constanteRepository = constanteRepository;
    }

    @Transactional(readOnly = true)
    public List<Constante> getConstantes() {

        return constanteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Constante getConstante(Integer idConstante) {

        return constanteRepository.findById(idConstante)
                .orElseThrow(() -> new NoSuchElementException(
                        "Constante con ID " + idConstante
                        + " no encontrada."));
    }

    @Transactional
    public void save(Constante constante) {

        if (constante.getAtributo() == null
                || constante.getAtributo().isBlank()) {

            throw new IllegalArgumentException(
                    "El atributo no puede estar vacío.");
        }

        if (constante.getValor() == null
                || constante.getValor().isBlank()) {

            throw new IllegalArgumentException(
                    "El valor no puede estar vacío.");
        }

        Optional<Constante> existente =
                constanteRepository.findByAtributo(
                        constante.getAtributo());

        if (existente.isPresent()
                && !existente.get().getIdConstante()
                        .equals(constante.getIdConstante())) {

            throw new IllegalArgumentException(
                    "Ya existe una constante con ese atributo.");
        }

        LocalDateTime ahora = LocalDateTime.now();

        if (constante.getIdConstante() == null) {

            constante.setFechaCreacion(ahora);

        } else {

            Constante anterior =
                    getConstante(constante.getIdConstante());

            constante.setFechaCreacion(
                    anterior.getFechaCreacion());
        }

        constante.setFechaModificacion(ahora);

        constanteRepository.saveAndFlush(constante);
    }

    @Transactional
    public void delete(Integer idConstante) {

        if (!constanteRepository.existsById(idConstante)) {

            throw new IllegalArgumentException(
                    "La constante con ID " + idConstante
                    + " no existe.");
        }

        try {

            constanteRepository.deleteById(idConstante);
            constanteRepository.flush();

        } catch (DataIntegrityViolationException e) {

            throw new IllegalStateException(
                    "No se puede eliminar la constante. "
                    + "Tiene datos asociados.", e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<Constante> findByAtributo(
            String atributo) {

        return constanteRepository.findByAtributo(atributo);
    }
}