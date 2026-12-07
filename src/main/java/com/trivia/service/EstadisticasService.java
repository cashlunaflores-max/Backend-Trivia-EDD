package com.trivia.service;

import com.trivia.algoritmos.Ordenamiento;
import com.trivia.dto.EstadisticasDtos.*;
import com.trivia.estructuras.Pila;
import com.trivia.estructuras.TablaHash;
import com.trivia.model.ParticipacionEntity;
import com.trivia.model.PartidaEntity;
import com.trivia.model.Pregunta;
import com.trivia.model.RespuestaEntity;
import com.trivia.repository.ParticipacionRepository;
import com.trivia.repository.PartidaRepository;
import com.trivia.repository.RespuestaRepository;
import com.trivia.repository.RespuestaRepository.AgregadoPregunta;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ranking y estadísticas calculados a partir de lo guardado en la base de datos.
 * Se leen las filas una vez, se agregan con una TablaHash propia y se ordenan con MergeSort /
 * QuickSort propios. El ranking se guarda 15 segundos en memoria para no repetir la consulta.
 */
@Service
public class EstadisticasService {

    private static final long VIDA_CACHE_MS = 15_000;

    private final ParticipacionRepository participaciones;
    private final PartidaRepository partidas;
    private final RespuestaRepository respuestas;
    private final BancoPreguntas banco;
    private final PersistenciaAsincrona persistencia;
    private final Map<String, CacheRanking> cache = new ConcurrentHashMap<>();

    public EstadisticasService(ParticipacionRepository participaciones, PartidaRepository partidas,
                               RespuestaRepository respuestas, BancoPreguntas banco,
                               PersistenciaAsincrona persistencia) {
        this.participaciones = participaciones;
        this.partidas = partidas;
        this.respuestas = respuestas;
        this.banco = banco;
        this.persistencia = persistencia;
    }

    private record CacheRanking(long creado, List<RankingEntrada> datos) {
    }

    private static final class Acumulado {
        private final String nombre;
        private int partidas;
        private int victorias;
        private int puntos;
        private int mejor;

        private Acumulado(String nombre) {
            this.nombre = nombre;
        }
    }

    // ---------------------------------------------------------------- ranking

    public List<RankingEntrada> ranking(String dificultad, String tipo, int limite) {
        if (limite < 1 || limite > 100) {
            throw error(HttpStatus.BAD_REQUEST, "El límite debe estar entre 1 y 100");
        }
        List<RankingEntrada> completo = rankingCompleto(normalizarDificultad(dificultad), normalizarTipo(tipo));
        return new ArrayList<>(completo.subList(0, Math.min(limite, completo.size())));
    }

    private List<RankingEntrada> rankingCompleto(String dificultad, String tipo) {
        String clave = dificultad + "|" + tipo;
        long ahora = System.currentTimeMillis();
        CacheRanking guardado = cache.get(clave);
        if (guardado != null && ahora - guardado.creado() < VIDA_CACHE_MS) {
            return guardado.datos();
        }
        List<RankingEntrada> nuevo = List.copyOf(calcularRanking(dificultad, tipo));
        cache.put(clave, new CacheRanking(ahora, nuevo));
        return nuevo;
    }

    private List<RankingEntrada> calcularRanking(String dificultad, String tipo) {
        // Tabla hash: nombre (en minúsculas) -> totales acumulados del jugador
        TablaHash<String, Acumulado> tabla = new TablaHash<>();
        for (ParticipacionEntity p : participaciones.findAll()) {
            if (!dificultad.isEmpty() && !dificultad.equals(p.getDificultad())) {
                continue;
            }
            if (!tipo.isEmpty() && !tipo.equals(p.getTipo())) {
                continue;
            }
            String clave = p.getNombre().toLowerCase(Locale.ROOT);
            Acumulado a = tabla.obtener(clave);
            if (a == null) {
                a = new Acumulado(p.getNombre());
                tabla.poner(clave, a);
            }
            a.partidas++;
            a.puntos += p.getPuntos();
            a.mejor = Math.max(a.mejor, p.getPuntos());
            if (p.getPosicion() == 1) {
                a.victorias++;
            }
        }
        Comparator<Acumulado> orden = Comparator.<Acumulado>comparingInt(a -> a.puntos).reversed()
                .thenComparing(Comparator.<Acumulado>comparingInt(a -> a.victorias).reversed())
                .thenComparing(a -> a.nombre.toLowerCase(Locale.ROOT));
        List<Acumulado> ordenados = Ordenamiento.mergeSort(tabla.valores(), orden);
        List<RankingEntrada> ranking = new ArrayList<>();
        int posicion = 1;
        for (Acumulado a : ordenados) {
            ranking.add(new RankingEntrada(posicion++, a.nombre, a.partidas, a.victorias, a.puntos, a.mejor));
        }
        return ranking;
    }

    // ------------------------------------------------------ estadísticas por jugador

    public EstadisticasJugador estadisticasJugador(String nombre) {
        List<ParticipacionEntity> lista = participaciones.findByNombreIgnoreCase(nombre == null ? "" : nombre.trim());
        if (lista.isEmpty()) {
            throw error(HttpStatus.NOT_FOUND, "No hay partidas guardadas para ese jugador");
        }
        int victorias = 0;
        int puntos = 0;
        int mejor = 0;
        int respondidas = 0;
        int aciertos = 0;
        for (ParticipacionEntity p : lista) {
            puntos += p.getPuntos();
            mejor = Math.max(mejor, p.getPuntos());
            respondidas += p.getRespondidas();
            aciertos += p.getAciertos();
            if (p.getPosicion() == 1) {
                victorias++;
            }
        }
        int posicion = 0;
        for (RankingEntrada r : rankingCompleto("", "")) {
            if (r.nombre().equalsIgnoreCase(lista.get(0).getNombre())) {
                posicion = r.posicion();
                break;
            }
        }
        return new EstadisticasJugador(lista.get(0).getNombre(), lista.size(), victorias, puntos, mejor,
                redondear((double) puntos / lista.size()), respondidas, aciertos,
                respondidas == 0 ? 0 : redondear(aciertos * 100.0 / respondidas), posicion);
    }

    // ------------------------------------------------------ detalle de una partida

    public List<RespuestaDetalle> respuestasDePartida(String codigo, String orden) {
        String modo = orden == null ? "cronologico" : orden.trim().toLowerCase(Locale.ROOT);
        if (!modo.equals("cronologico") && !modo.equals("reciente")) {
            throw error(HttpStatus.BAD_REQUEST, "El orden debe ser 'cronologico' o 'reciente'");
        }
        PartidaEntity partida = partidas.findFirstByCodigoOrderByIdDesc(codigo == null ? "" : codigo.toUpperCase())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Partida no encontrada o aún no guardada"));
        List<RespuestaEntity> filas = respuestas.findByPartidaIdOrderByIdAsc(partida.getId());

        List<RespuestaDetalle> detalle = new ArrayList<>();
        for (RespuestaEntity r : filas) {
            detalle.add(aDetalle(r));
        }
        if (modo.equals("cronologico")) {
            return detalle;
        }
        // "reciente": se apilan todas y se desapilan -> la última respondida sale primero
        Pila<RespuestaDetalle> pila = new Pila<>();
        for (RespuestaDetalle d : detalle) {
            pila.apilar(d);
        }
        List<RespuestaDetalle> invertido = new ArrayList<>();
        while (!pila.estaVacia()) {
            invertido.add(pila.desapilar());
        }
        return invertido;
    }

    private RespuestaDetalle aDetalle(RespuestaEntity r) {
        Pregunta q = banco.buscar(r.getPreguntaId()); // tabla hash: O(1)
        return new RespuestaDetalle(r.getPreguntaId(), q == null ? "(pregunta eliminada)" : q.texto(),
                r.getJugador(), r.getOpcion(), r.isCorrecta(), r.getTiempoMs());
    }

    // ------------------------------------------------------ preguntas más falladas

    public List<PreguntaEstadistica> preguntasMasFalladas(int limite) {
        if (limite < 1 || limite > 100) {
            throw error(HttpStatus.BAD_REQUEST, "El límite debe estar entre 1 y 100");
        }
        List<PreguntaEstadistica> lista = new ArrayList<>();
        for (AgregadoPregunta fila : respuestas.agregadoPorPregunta()) {
            int total = fila.getTotal() == null ? 0 : fila.getTotal().intValue();
            int aciertos = fila.getAciertos() == null ? 0 : fila.getAciertos().intValue();
            if (total == 0) {
                continue;
            }
            Pregunta q = banco.buscar(fila.getPreguntaId());
            lista.add(new PreguntaEstadistica(fila.getPreguntaId(), q == null ? "(pregunta eliminada)" : q.texto(),
                    q == null ? "" : q.categoria(), q == null ? "" : q.dificultad(), total, aciertos,
                    redondear((total - aciertos) * 100.0 / total)));
        }
        // QuickSort propio (en el lugar). El criterio de desempate evita elementos "iguales".
        Ordenamiento.quickSort(lista, Comparator.comparingDouble(PreguntaEstadistica::porcentajeError).reversed()
                .thenComparing(Comparator.comparingInt(PreguntaEstadistica::respuestas).reversed())
                .thenComparingLong(PreguntaEstadistica::preguntaId));
        return new ArrayList<>(lista.subList(0, Math.min(limite, lista.size())));
    }

    // ------------------------------------------------------ vista de las estructuras

    public EstructurasVista estructuras() {
        IndicePreguntas.Instantanea s = banco.instantanea();
        return new EstructurasVista(s.total(), s.alturaArbol(), s.resumenCategorias(), s.tamanoTabla(),
                s.capacidadTabla(), Math.round(s.factorCarga() * 1000) / 1000.0, persistencia.pendientes());
    }

    // ------------------------------------------------------ utilidades

    private String normalizarDificultad(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            return "";
        }
        String d = entrada.trim().toLowerCase(Locale.ROOT);
        if (!d.equals("easy") && !d.equals("medium") && !d.equals("hard")) {
            throw error(HttpStatus.BAD_REQUEST, "Dificultad inválida");
        }
        return d;
    }

    private String normalizarTipo(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            return "";
        }
        String t = entrada.trim().toUpperCase(Locale.ROOT);
        if (!t.equals("INDIVIDUAL") && !t.equals("MULTIJUGADOR")) {
            throw error(HttpStatus.BAD_REQUEST, "Tipo inválido: use INDIVIDUAL o MULTIJUGADOR");
        }
        return t;
    }

    private static double redondear(double valor) {
        return Math.round(valor * 10) / 10.0;
    }

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
}
