package com.trivia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.trivia.dto.EstadisticasDtos.EstadisticasJugador;
import com.trivia.dto.EstadisticasDtos.PreguntaEstadistica;
import com.trivia.dto.EstadisticasDtos.RankingEntrada;
import com.trivia.dto.EstadisticasDtos.RespuestaDetalle;
import com.trivia.model.ParticipacionEntity;
import com.trivia.model.PartidaEntity;
import com.trivia.model.RespuestaEntity;
import com.trivia.repository.ParticipacionRepository;
import com.trivia.repository.PartidaRepository;
import com.trivia.repository.RespuestaRepository;
import com.trivia.repository.RespuestaRepository.AgregadoPregunta;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class EstadisticasServiceTest {

    private static ParticipacionEntity fila(long partida, String nombre, int puntos, int posicion) {
        return new ParticipacionEntity(partida, nombre, puntos, posicion, true, 2, 1, "MULTIJUGADOR", "");
    }

    private static AgregadoPregunta agregado(long id, long total, long aciertos) {
        return new AgregadoPregunta() {
            public Long getPreguntaId() {
                return id;
            }

            public Long getTotal() {
                return total;
            }

            public Long getAciertos() {
                return aciertos;
            }
        };
    }

    private EstadisticasService servicio() {
        List<ParticipacionEntity> todas = List.of(
                fila(1, "Ana", 30, 1), fila(1, "Beto", 20, 2), fila(1, "Carla", 20, 3),
                fila(2, "ana", 10, 2), fila(2, "Beto", 40, 1));
        ParticipacionRepository participaciones = PruebasUtil.repositorio(ParticipacionRepository.class, Map.of(
                "findAll", a -> todas,
                "findByNombreIgnoreCase", a -> todas.stream().filter(p -> p.getNombre().equalsIgnoreCase((String) a[0])).toList()));

        PartidaRepository partidas = PruebasUtil.repositorio(PartidaRepository.class, Map.of(
                "findFirstByCodigoOrderByIdDesc", a -> "ABC123".equals(a[0])
                        ? Optional.of(new PartidaEntity("ABC123", "INDIVIDUAL", null, 3, "", "", Instant.now(), "Ana"))
                        : Optional.empty()));

        List<RespuestaEntity> filasRespuestas = List.of(
                new RespuestaEntity(1L, 1L, "Ana", 0, true, 1200),
                new RespuestaEntity(1L, 2L, "Ana", 1, false, 800),
                new RespuestaEntity(1L, 99L, "Ana", 2, false, 500));
        RespuestaRepository respuestas = PruebasUtil.repositorio(RespuestaRepository.class, Map.of(
                "findByPartidaIdOrderByIdAsc", a -> filasRespuestas,
                "agregadoPorPregunta", a -> List.of(agregado(1, 10, 9), agregado(2, 10, 2), agregado(3, 4, 2), agregado(4, 10, 2))));

        AlmacenResultados almacen = new AlmacenResultados(null, null, null);
        return new EstadisticasService(participaciones, partidas, respuestas, PruebasUtil.bancoDePrueba(),
                new PersistenciaAsincrona(almacen));
    }

    @Test
    void elRankingAgrupaPorNombreSinImportarMayusculasYOrdenaPorPuntos() {
        List<RankingEntrada> ranking = servicio().ranking(null, null, 10);
        assertEquals(3, ranking.size());
        assertEquals("Beto", ranking.get(0).nombre());   // 20 + 40 = 60
        assertEquals(60, ranking.get(0).puntosTotales());
        assertEquals(1, ranking.get(0).victorias());
        assertEquals("Ana", ranking.get(1).nombre());    // 30 + 10 = 40
        assertEquals(2, ranking.get(1).partidas());
        assertEquals("Carla", ranking.get(2).nombre());
        assertEquals(3, ranking.get(2).posicion());
    }

    @Test
    void elRankingRespetaElLimiteYRechazaValoresInvalidos() {
        EstadisticasService s = servicio();
        assertEquals(2, s.ranking(null, null, 2).size());
        assertThrows(ResponseStatusException.class, () -> s.ranking(null, null, 0));
        assertThrows(ResponseStatusException.class, () -> s.ranking("imposible", null, 5));
        assertThrows(ResponseStatusException.class, () -> s.ranking(null, "OTRO", 5));
    }

    @Test
    void estadisticasDeUnJugador() {
        EstadisticasJugador e = servicio().estadisticasJugador("beto");
        assertEquals("Beto", e.nombre());
        assertEquals(2, e.partidas());
        assertEquals(1, e.victorias());
        assertEquals(40, e.mejorPuntaje());
        assertEquals(30.0, e.promedioPuntos());
        assertEquals(1, e.posicionRanking());
        assertEquals(50.0, e.porcentajeAcierto());
        assertThrows(ResponseStatusException.class, () -> servicio().estadisticasJugador("nadie"));
    }

    @Test
    void elDetalleDeUnaPartidaPuedeVenirEnOrdenCronologicoOReciente() {
        EstadisticasService s = servicio();
        List<RespuestaDetalle> normal = s.respuestasDePartida("abc123", "cronologico");
        assertEquals(List.of(1L, 2L, 99L), normal.stream().map(RespuestaDetalle::preguntaId).toList());
        assertEquals("Pregunta 1", normal.get(0).pregunta());
        assertEquals("(pregunta eliminada)", normal.get(2).pregunta());

        List<RespuestaDetalle> reciente = s.respuestasDePartida("ABC123", "reciente"); // usa la Pila
        assertEquals(List.of(99L, 2L, 1L), reciente.stream().map(RespuestaDetalle::preguntaId).toList());

        assertThrows(ResponseStatusException.class, () -> s.respuestasDePartida("ABC123", "otro"));
        assertThrows(ResponseStatusException.class, () -> s.respuestasDePartida("NOEXISTE", "cronologico"));
    }

    @Test
    void laPreguntaMasFalladaAparecePrimero() {
        List<PreguntaEstadistica> lista = servicio().preguntasMasFalladas(10);
        // errores: p2 = 80 %, p4 = 80 %, p3 = 50 %, p1 = 10 %. Empate p2/p4: más respuestas, luego menor id
        assertEquals(List.of(2L, 4L, 3L, 1L), lista.stream().map(PreguntaEstadistica::preguntaId).toList());
        assertEquals(80.0, lista.get(0).porcentajeError());
        assertEquals(2, servicio().preguntasMasFalladas(2).size());
    }
}
