package com.trivia.controller;

import com.trivia.config.AdminGuard;
import com.trivia.dto.EstadisticasDtos.*;
import com.trivia.service.EstadisticasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints NUEVOS (no reemplazan ninguno existente). */
@RestController
@RequestMapping("/api")
public class EstadisticasController {

    private static final String CABECERA_ADMIN = "X-Admin-Key";

    private final EstadisticasService servicio;
    private final AdminGuard admin;

    public EstadisticasController(EstadisticasService servicio, AdminGuard admin) {
        this.servicio = servicio;
        this.admin = admin;
    }

    @GetMapping("/ranking")
    public List<RankingEntrada> ranking(@RequestParam(required = false) String dificultad,
                                        @RequestParam(required = false) String tipo,
                                        @RequestParam(defaultValue = "10") int limite) {
        return servicio.ranking(dificultad, tipo, limite);
    }

    @GetMapping("/jugadores/{nombre}/estadisticas")
    public EstadisticasJugador estadisticas(@PathVariable String nombre) {
        return servicio.estadisticasJugador(nombre);
    }

    @GetMapping("/partidas/{id}/respuestas")
    public List<RespuestaDetalle> respuestas(@PathVariable String id,
                                             @RequestParam(defaultValue = "cronologico") String orden) {
        return servicio.respuestasDePartida(id, orden);
    }

    @GetMapping("/estadisticas/preguntas")
    public List<PreguntaEstadistica> preguntas(@RequestParam(defaultValue = "10") int limite) {
        return servicio.preguntasMasFalladas(limite);
    }

    @GetMapping("/preguntas/estructuras")
    public EstructurasVista estructuras(@RequestHeader(value = CABECERA_ADMIN, required = false) String clave) {
        admin.exigir(clave);
        return servicio.estructuras();
    }
}
