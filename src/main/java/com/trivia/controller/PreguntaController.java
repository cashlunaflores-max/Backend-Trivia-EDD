package com.trivia.controller;

import com.trivia.config.AdminGuard;
import com.trivia.dto.Dtos.PreguntaAdminVista;
import com.trivia.dto.Dtos.PreguntaAleatoriaVista;
import com.trivia.dto.Dtos.PreguntaRequest;
import com.trivia.dto.Dtos.VerificarRequest;
import com.trivia.dto.Dtos.VerificarResultado;
import com.trivia.model.Pregunta;
import com.trivia.model.PreguntaEntity;
import com.trivia.repository.PreguntaRepository;
import com.trivia.service.BancoPreguntas;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/preguntas")
public class PreguntaController {

    private static final Set<String> DIFICULTADES = Set.of("easy", "medium", "hard");
    private static final String CABECERA_ADMIN = "X-Admin-Key";

    private final PreguntaRepository repositorio;
    private final BancoPreguntas banco;
    private final AdminGuard admin;

    public PreguntaController(PreguntaRepository repositorio, BancoPreguntas banco, AdminGuard admin) {
        this.repositorio = repositorio;
        this.banco = banco;
        this.admin = admin;
    }

    @GetMapping
    public List<PreguntaAdminVista> listar(@RequestHeader(value = CABECERA_ADMIN, required = false) String clave,
                                           @RequestParam(required = false) String categoria,
                                           @RequestParam(required = false) String dificultad) {
        admin.exigir(clave);
        return repositorio.findAll().stream()
                .filter(e -> categoria == null || e.getCategoria().equalsIgnoreCase(categoria))
                .filter(e -> dificultad == null || e.getDificultad().equalsIgnoreCase(dificultad))
                .map(this::vista)
                .toList();
    }

    @GetMapping("/aleatorias")
    public List<PreguntaAleatoriaVista> aleatorias(@RequestParam(defaultValue = "10") int cantidad,
                                                   @RequestParam(required = false) String categoria,
                                                   @RequestParam(required = false) String dificultad) {
        if (cantidad < 1 || cantidad > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe estar entre 1 y 50");
        }
        String dif = dificultad == null ? "" : dificultad.trim().toLowerCase();
        if (!dif.isEmpty() && !DIFICULTADES.contains(dif)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dificultad inválida");
        }
        String cat = categoria == null ? "" : categoria.trim();
        List<Pregunta> encontradas = banco.seleccionar(cantidad, cat.isEmpty() ? List.of() : List.of(cat), dif);
        if (encontradas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay preguntas para los filtros indicados");
        }
        List<PreguntaAleatoriaVista> resultado = new ArrayList<>();
        for (Pregunta e : encontradas) {
            List<String> opciones = new ArrayList<>(e.opciones());
            Collections.shuffle(opciones);
            resultado.add(new PreguntaAleatoriaVista(e.id(), e.categoria(), e.texto(), opciones, e.dificultad()));
        }
        return resultado;
    }

    @PostMapping("/verificar")
    public VerificarResultado verificar(@RequestBody VerificarRequest req) {
        if (req == null || req.preguntaId() == null || req.respuesta() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de verificación inválidos");
        }
        Pregunta e = banco.buscar(req.preguntaId()); // búsqueda en la tabla hash
        if (e == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pregunta no encontrada");
        }
        String correcta = e.opciones().get(e.correcta());
        return new VerificarResultado(correcta.equals(req.respuesta()), correcta);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PreguntaAdminVista crear(@RequestHeader(value = CABECERA_ADMIN, required = false) String clave,
                                    @RequestBody PreguntaRequest req) {
        admin.exigir(clave);
        if (req == null || req.texto() == null || req.texto().isBlank()
                || req.opciones() == null || req.opciones().size() != 4
                || req.opciones().stream().anyMatch(o -> o == null || o.isBlank())
                || req.correcta() == null || req.correcta() < 0 || req.correcta() > 3
                || req.categoria() == null || req.categoria().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de la pregunta inválidos");
        }
        String dif = req.dificultad() == null || req.dificultad().isBlank() ? "medium" : req.dificultad().trim().toLowerCase();
        if (!DIFICULTADES.contains(dif)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dificultad inválida");
        }
        if (repositorio.existsByTexto(req.texto().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La pregunta ya existe");
        }
        PreguntaEntity e = new PreguntaEntity(req.texto().trim(), req.opciones().get(0).trim(), req.opciones().get(1).trim(),
                req.opciones().get(2).trim(), req.opciones().get(3).trim(), req.correcta(), req.categoria().trim(), dif);
        PreguntaEntity guardada = repositorio.save(e);
        banco.invalidar(); // el índice en memoria se reconstruye con la nueva pregunta
        return vista(guardada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@RequestHeader(value = CABECERA_ADMIN, required = false) String clave, @PathVariable Long id) {
        admin.exigir(clave);
        if (!repositorio.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pregunta no encontrada");
        }
        repositorio.deleteById(id);
        banco.invalidar();
    }

    private PreguntaAdminVista vista(PreguntaEntity e) {
        return new PreguntaAdminVista(e.getId(), e.getTexto(), e.getOpciones(), e.getCorrecta(), e.getCategoria(), e.getDificultad());
    }
}
