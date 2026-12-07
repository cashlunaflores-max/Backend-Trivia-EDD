package com.trivia.controller;

import com.trivia.dto.Dtos.*;
import com.trivia.service.PartidaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PartidaController {

    private static final String CABECERA_TOKEN = "X-Jugador-Token";

    private final PartidaService servicio;

    public PartidaController(PartidaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/partidas")
    @ResponseStatus(HttpStatus.CREATED)
    public SesionJugador crear(@RequestBody CrearPartidaRequest req) {
        return servicio.crear(req);
    }

    @PostMapping("/partidas/{id}/unirse")
    public SesionJugador unirse(@PathVariable String id, @RequestBody UnirseRequest req) {
        return servicio.unirse(id, req);
    }

    @PostMapping("/partidas/{id}/iniciar")
    public PartidaVista iniciar(@PathVariable String id,
                                @RequestHeader(value = CABECERA_TOKEN, required = false) String token) {
        return servicio.iniciar(id, token);
    }

    @GetMapping("/partidas/{id}")
    public PartidaVista estado(@PathVariable String id) {
        return servicio.estado(id);
    }

    @GetMapping(value = "/partidas/{id}/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter eventos(@PathVariable String id) {
        return servicio.suscribir(id);
    }

    @GetMapping("/partidas/{id}/pregunta")
    public PreguntaVista pregunta(@PathVariable String id) {
        return servicio.preguntaActual(id);
    }

    @PostMapping("/partidas/{id}/responder")
    public RespuestaResultado responder(@PathVariable String id,
                                        @RequestHeader(value = CABECERA_TOKEN, required = false) String token,
                                        @RequestBody RespuestaRequest req) {
        return servicio.responder(id, token, req);
    }

    @PostMapping("/partidas/{id}/siguiente")
    public PartidaVista siguiente(@PathVariable String id,
                                  @RequestHeader(value = CABECERA_TOKEN, required = false) String token) {
        return servicio.siguiente(id, token);
    }

    @PostMapping("/partidas/{id}/saltar-turno")
    public PartidaVista saltarTurno(@PathVariable String id,
                                    @RequestHeader(value = CABECERA_TOKEN, required = false) String token) {
        return servicio.saltarTurno(id, token);
    }

    @PostMapping("/partidas/{id}/salir")
    public PartidaVista salir(@PathVariable String id,
                              @RequestHeader(value = CABECERA_TOKEN, required = false) String token) {
        return servicio.salir(id, token);
    }

    @PostMapping("/partidas/{id}/expulsar/{jugadorId}")
    public PartidaVista expulsar(@PathVariable String id, @PathVariable String jugadorId,
                                 @RequestHeader(value = CABECERA_TOKEN, required = false) String token) {
        return servicio.expulsar(id, token, jugadorId);
    }

    @GetMapping("/partidas/{id}/resultados")
    public Resultado resultados(@PathVariable String id) {
        return servicio.resultados(id);
    }

    @GetMapping("/resultados")
    public List<Resultado> historial() {
        return servicio.historial();
    }
}
