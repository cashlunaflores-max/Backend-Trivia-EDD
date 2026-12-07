package com.trivia.service;

import com.trivia.dto.Dtos.JugadorVista;
import com.trivia.dto.Dtos.Resultado;
import com.trivia.estructuras.TablaHash;
import com.trivia.model.Modalidad;
import com.trivia.model.ParticipacionEntity;
import com.trivia.model.PartidaEntity;
import com.trivia.model.RegistroRespuesta;
import com.trivia.model.RespuestaEntity;
import com.trivia.model.TipoPartida;
import com.trivia.repository.ParticipacionRepository;
import com.trivia.repository.PartidaRepository;
import com.trivia.repository.RespuestaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Lee y escribe en MySQL los resultados de las partidas. Solo lo usan hilos de fondo o el arranque. */
@Service
public class AlmacenResultados {

    private final PartidaRepository partidas;
    private final ParticipacionRepository participaciones;
    private final RespuestaRepository respuestas;

    public AlmacenResultados(PartidaRepository partidas, ParticipacionRepository participaciones,
                             RespuestaRepository respuestas) {
        this.partidas = partidas;
        this.participaciones = participaciones;
        this.respuestas = respuestas;
    }

    /** Guarda una partida completa (partida + participaciones + respuestas) en una sola transacción. */
    @Transactional
    public void guardar(EventoPartida e) {
        String tipo = e.tipo().name();
        PartidaEntity partida = partidas.save(new PartidaEntity(e.codigo(), tipo,
                e.modalidad() == null ? null : e.modalidad().name(), e.preguntasJugadas(),
                recortar(String.join(", ", e.categorias()), 500), e.dificultad(), e.fecha(),
                recortar(e.ganador(), 100)));

        // jugadorId -> {respondidas, aciertos}
        TablaHash<String, int[]> conteo = new TablaHash<>();
        for (RegistroRespuesta r : e.respuestas()) {
            int[] c = conteo.obtener(r.jugadorId());
            if (c == null) {
                c = new int[2];
                conteo.poner(r.jugadorId(), c);
            }
            c[0]++;
            if (r.correcta()) {
                c[1]++;
            }
        }

        List<ParticipacionEntity> filas = new ArrayList<>();
        int posicion = 1;
        for (JugadorVista j : e.clasificacion()) {
            int[] c = conteo.obtener(j.id());
            filas.add(new ParticipacionEntity(partida.getId(), recortar(j.nombre(), 100), j.puntos(), posicion++, j.activo(),
                    c == null ? 0 : c[0], c == null ? 0 : c[1], tipo, e.dificultad()));
        }
        participaciones.saveAll(filas);

        List<RespuestaEntity> detalle = new ArrayList<>();
        for (RegistroRespuesta r : e.respuestas()) {
            detalle.add(new RespuestaEntity(partida.getId(), (long) r.preguntaId(), recortar(r.jugadorNombre(), 100), r.opcion(),
                    r.correcta(), r.tiempoMs()));
        }
        respuestas.saveAll(detalle);
    }

    /** Evita que un texto demasiado largo haga fallar el guardado de toda la partida. */
    private static String recortar(String texto, int maximo) {
        return texto == null || texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }

    /** Últimas 100 partidas guardadas, de la más antigua a la más reciente. */
    @Transactional(readOnly = true)
    public List<Resultado> cargarRecientes() {
        List<PartidaEntity> recientes = partidas.findTop100ByOrderByIdDesc();
        List<Resultado> salida = new ArrayList<>();
        for (int i = recientes.size() - 1; i >= 0; i--) {
            PartidaEntity pe = recientes.get(i);
            List<JugadorVista> clasificacion = new ArrayList<>();
            for (ParticipacionEntity p : participaciones.findByPartidaIdOrderByPosicionAsc(pe.getId())) {
                clasificacion.add(new JugadorVista("h" + p.getId(), p.getNombre(), p.getPuntos(), p.isActivo()));
            }
            Modalidad modalidad = pe.getModalidad() == null ? null : Modalidad.valueOf(pe.getModalidad());
            salida.add(new Resultado(pe.getCodigo(), TipoPartida.valueOf(pe.getTipo()), modalidad, pe.getFechaFin(),
                    clasificacion, pe.getGanador()));
        }
        return salida;
    }
}
