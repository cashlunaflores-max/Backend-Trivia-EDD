package com.trivia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.trivia.dto.Dtos.CrearPartidaRequest;
import com.trivia.dto.Dtos.RespuestaRequest;
import com.trivia.dto.Dtos.Resultado;
import com.trivia.dto.Dtos.SesionJugador;
import com.trivia.dto.Dtos.UnirseRequest;
import com.trivia.model.EstadoPartida;
import com.trivia.model.Modalidad;
import com.trivia.model.TipoPartida;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class PartidaServiceTest {

    private final List<EventoPartida> guardados = Collections.synchronizedList(new ArrayList<>());
    private final PersistenciaAsincrona persistencia;
    private final PartidaService servicio;

    PartidaServiceTest() {
        AlmacenResultados almacen = new AlmacenResultados(null, null, null) {
            @Override
            public void guardar(EventoPartida e) {
                guardados.add(e);
            }

            @Override
            public List<Resultado> cargarRecientes() {
                return List.of();
            }
        };
        persistencia = new PersistenciaAsincrona(almacen);
        persistencia.iniciar();
        servicio = new PartidaService(PruebasUtil.bancoDePrueba(), new NotificadorPartidas(), persistencia, almacen);
    }

    private void esperarGuardados(int cantidad) throws InterruptedException {
        for (int i = 0; i < 100 && guardados.size() < cantidad; i++) {
            Thread.sleep(20);
        }
    }

    private String mensaje(Runnable accion) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, accion::run);
        return e.getReason();
    }

    @Test
    void partidaIndividualRecorreTodasLasPreguntasYSeGuardaEnSegundoPlano() throws Exception {
        SesionJugador s = servicio.crear(new CrearPartidaRequest("Samuel", TipoPartida.INDIVIDUAL, null, 3, null, null, null));
        String id = s.partida().id();
        int puntos = 0;
        for (int n = 1; n <= 3; n++) {
            assertEquals(n, servicio.preguntaActual(id).numero());
            var r = servicio.responder(id, s.token(), new RespuestaRequest(0));
            puntos += r.puntosGanados();
            assertTrue(r.preguntaCerrada());
            assertEquals(n < 3, r.quedanPreguntas());
            assertEquals("La pregunta ya fue cerrada", mensaje(() -> servicio.responder(id, s.token(), new RespuestaRequest(0))));
            servicio.siguiente(id, s.token());
        }
        assertEquals(EstadoPartida.FINALIZADA, servicio.estado(id).estado());
        Resultado res = servicio.resultados(id);
        assertEquals("Samuel", res.ganador());
        assertEquals(puntos, res.clasificacion().get(0).puntos());

        esperarGuardados(1);
        assertEquals(1, guardados.size());
        assertEquals(3, guardados.get(0).respuestas().size());
        assertEquals(3, guardados.get(0).preguntasJugadas());
    }

    @Test
    void enPorTurnosElTurnoRotaEntreLosJugadores() {
        SesionJugador ana = servicio.crear(new CrearPartidaRequest("Ana", TipoPartida.MULTIJUGADOR, Modalidad.POR_TURNOS, 4, 30, null, null));
        String id = ana.partida().id();
        SesionJugador beto = servicio.unirse(id, new UnirseRequest("Beto"));
        SesionJugador carla = servicio.unirse(id, new UnirseRequest("Carla"));
        servicio.iniciar(id, ana.token());

        List<SesionJugador> orden = List.of(ana, beto, carla, ana);
        for (SesionJugador esperado : orden) {
            assertEquals(esperado.jugadorId(), servicio.estado(id).turnoJugadorId());
            SesionJugador intruso = esperado == ana ? beto : ana;
            assertEquals("No es tu turno", mensaje(() -> servicio.responder(id, intruso.token(), new RespuestaRequest(0))));
            servicio.responder(id, esperado.token(), new RespuestaRequest(0));
            servicio.siguiente(id, ana.token());
        }
        assertEquals(EstadoPartida.FINALIZADA, servicio.estado(id).estado());
    }

    @Test
    void siSaleQuienTieneElTurnoLaPreguntaSeCierraYElTurnoSaltaAlSiguiente() {
        SesionJugador ana = servicio.crear(new CrearPartidaRequest("Ana", TipoPartida.MULTIJUGADOR, Modalidad.POR_TURNOS, 4, 30, null, null));
        String id = ana.partida().id();
        SesionJugador beto = servicio.unirse(id, new UnirseRequest("Beto"));
        SesionJugador carla = servicio.unirse(id, new UnirseRequest("Carla"));
        servicio.iniciar(id, ana.token());
        servicio.responder(id, ana.token(), new RespuestaRequest(0));
        servicio.siguiente(id, ana.token());

        assertEquals(beto.jugadorId(), servicio.estado(id).turnoJugadorId());
        servicio.salir(id, beto.token());
        assertTrue(servicio.estado(id).preguntaCerrada());
        servicio.siguiente(id, ana.token());
        assertEquals(carla.jugadorId(), servicio.estado(id).turnoJugadorId());
        assertEquals("Ya no participas en esta partida",
                mensaje(() -> servicio.responder(id, beto.token(), new RespuestaRequest(0))));
    }

    @Test
    void enTiempoRealLaPreguntaSeCierraCuandoTodosRespondieron() {
        SesionJugador ana = servicio.crear(new CrearPartidaRequest("Ana", TipoPartida.MULTIJUGADOR, Modalidad.TIEMPO_REAL, 2, 30, List.of("historia"), "easy"));
        String id = ana.partida().id();
        assertEquals(List.of("Historia"), ana.partida().categorias());
        SesionJugador beto = servicio.unirse(id, new UnirseRequest("Beto"));
        servicio.iniciar(id, ana.token());

        servicio.responder(id, ana.token(), new RespuestaRequest(1));
        assertFalse(servicio.estado(id).preguntaCerrada());
        servicio.responder(id, beto.token(), new RespuestaRequest(2));
        assertTrue(servicio.estado(id).preguntaCerrada());
        assertNotNull(servicio.estado(id).opcionCorrecta());
    }

    @Test
    void validaLosDatosDeEntradaConLosMismosMensajesDeSiempre() {
        assertEquals("Categoría inválida: Zzz", mensaje(() ->
                servicio.crear(new CrearPartidaRequest("X", TipoPartida.INDIVIDUAL, null, 3, null, List.of("Zzz"), null))));
        assertEquals("Dificultad inválida", mensaje(() ->
                servicio.crear(new CrearPartidaRequest("X", TipoPartida.INDIVIDUAL, null, 3, null, null, "imposible"))));
        assertEquals("Partida no encontrada", mensaje(() -> servicio.estado("NOEXISTE")));
        assertEquals("Partida no encontrada", mensaje(() -> servicio.resultados("NOEXISTE")));
    }

    @Test
    void unaPartidaIndividualAbandonadaSeEliminaYNoSeGuarda() throws Exception {
        SesionJugador s = servicio.crear(new CrearPartidaRequest("Zeta", TipoPartida.INDIVIDUAL, null, 3, null, null, null));
        servicio.salir(s.partida().id(), s.token());
        Thread.sleep(150);
        assertEquals(0, guardados.size());
        assertEquals("Partida no encontrada", mensaje(() -> servicio.estado(s.partida().id())));
    }
}
