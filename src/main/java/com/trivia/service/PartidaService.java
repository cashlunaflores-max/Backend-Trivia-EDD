package com.trivia.service;

import com.trivia.algoritmos.Ordenamiento;
import com.trivia.dto.Dtos.*;
import com.trivia.estructuras.ListaEnlazada;
import com.trivia.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PartidaService {

    private static final Logger LOG = LoggerFactory.getLogger(PartidaService.class);

    private static final int PUNTOS_ACIERTO = 10;
    private static final int MAX_JUGADORES = 8;
    private static final int SEGUNDOS_POR_DEFECTO = 20;
    private static final int SEGUNDOS_MINIMO = 5;
    private static final int SEGUNDOS_MAXIMO = 120;
    private static final int PAUSA_ENTRE_PREGUNTAS = 5;
    private static final int MAX_HISTORIAL_EN_MEMORIA = 500;
    private static final Duration RETENCION_FINALIZADA = Duration.ofMinutes(10);
    private static final Duration INACTIVIDAD_MAXIMA = Duration.ofHours(2);

    private final Map<String, Partida> partidas = new ConcurrentHashMap<>();
    /** Resultados recientes en memoria (el historial completo está en la base de datos). */
    private final ListaEnlazada<Resultado> historial = new ListaEnlazada<>();
    private final SecureRandom azar = new SecureRandom();
    private final BancoPreguntas banco;
    private final NotificadorPartidas notificador;
    private final PersistenciaAsincrona persistencia;
    private final AlmacenResultados almacen;

    public PartidaService(BancoPreguntas banco, NotificadorPartidas notificador,
                          PersistenciaAsincrona persistencia, AlmacenResultados almacen) {
        this.banco = banco;
        this.notificador = notificador;
        this.persistencia = persistencia;
        this.almacen = almacen;
    }

    /** Al arrancar, recupera de la base de datos las últimas partidas para que /api/resultados no empiece vacío. */
    @EventListener(ApplicationReadyEvent.class)
    public void cargarHistorial() {
        try {
            List<Resultado> previos = almacen.cargarRecientes();
            synchronized (this) {
                for (Resultado r : previos) {
                    agregarHistorial(r);
                }
            }
        } catch (Exception e) {
            LOG.warn("No se pudo cargar el historial guardado: {}", e.getMessage());
        }
    }

    public synchronized SesionJugador crear(CrearPartidaRequest req) {
        if (req == null || req.nombre() == null || req.nombre().isBlank()) {
            throw error(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (req.tipo() == null) {
            throw error(HttpStatus.BAD_REQUEST, "El tipo de partida es obligatorio");
        }
        int total = req.totalPreguntas() == null ? 10 : req.totalPreguntas();
        if (total < 1) {
            throw error(HttpStatus.BAD_REQUEST, "El total de preguntas debe ser mayor a 0");
        }
        List<String> categorias = normalizarCategorias(req.categorias());
        String dificultad = normalizarDificultad(req.dificultad());
        total = Math.min(total, banco.disponibles(categorias, dificultad));
        if (total < 1) {
            throw error(HttpStatus.CONFLICT, "No hay preguntas para los filtros indicados");
        }
        Modalidad modalidad = null;
        int segundos = 0;
        if (req.tipo() == TipoPartida.MULTIJUGADOR) {
            modalidad = req.modalidad() == null ? Modalidad.TIEMPO_REAL : req.modalidad();
            segundos = req.segundosPorPregunta() == null ? SEGUNDOS_POR_DEFECTO : req.segundosPorPregunta();
            if (segundos < SEGUNDOS_MINIMO || segundos > SEGUNDOS_MAXIMO) {
                throw error(HttpStatus.BAD_REQUEST, "El tiempo por pregunta debe estar entre 5 y 120 segundos");
            }
        }
        String id = generarCodigo();
        Partida p = new Partida(id, req.tipo(), modalidad, total, segundos, categorias, dificultad);
        Jugador anfitrion = nuevoJugador(req.nombre().trim());
        p.jugadores.add(anfitrion);
        p.anfitrionId = anfitrion.id;
        if (p.tipo == TipoPartida.INDIVIDUAL) {
            prepararPreguntas(p);
            comenzar(p);
        } else {
            p.estado = EstadoPartida.ESPERANDO;
        }
        partidas.put(id, p);
        return new SesionJugador(anfitrion.id, anfitrion.token, vista(p));
    }

    public synchronized SesionJugador unirse(String id, UnirseRequest req) {
        Partida p = obtener(id);
        if (p.tipo != TipoPartida.MULTIJUGADOR) {
            throw error(HttpStatus.CONFLICT, "La partida es individual");
        }
        if (p.estado != EstadoPartida.ESPERANDO) {
            throw error(HttpStatus.CONFLICT, "La partida ya no acepta participantes");
        }
        if (req == null || req.nombre() == null || req.nombre().isBlank()) {
            throw error(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (p.jugadores.size() >= MAX_JUGADORES) {
            throw error(HttpStatus.CONFLICT, "La sala está llena");
        }
        String nombre = req.nombre().trim();
        boolean repetido = p.jugadores.stream().anyMatch(j -> j.nombre.equalsIgnoreCase(nombre));
        if (repetido) {
            throw error(HttpStatus.CONFLICT, "Ya existe un participante con ese nombre");
        }
        Jugador j = nuevoJugador(nombre);
        p.jugadores.add(j);
        cambio(p);
        return new SesionJugador(j.id, j.token, vista(p));
    }

    public synchronized PartidaVista iniciar(String id, String token) {
        Partida p = obtener(id);
        if (p.tipo != TipoPartida.MULTIJUGADOR) {
            throw error(HttpStatus.CONFLICT, "La partida individual inicia automáticamente");
        }
        if (p.estado != EstadoPartida.ESPERANDO) {
            throw error(HttpStatus.CONFLICT, "La partida ya fue iniciada");
        }
        verificarAnfitrion(p, token);
        if (p.jugadores.size() < 2) {
            throw error(HttpStatus.CONFLICT, "Se necesitan al menos 2 participantes");
        }
        prepararPreguntas(p);
        comenzar(p);
        cambio(p);
        return vista(p);
    }

    public synchronized PartidaVista estado(String id) {
        return vista(obtener(id));
    }

    public synchronized SseEmitter suscribir(String id) {
        Partida p = obtener(id);
        return notificador.suscribir(p.id, vista(p));
    }

    public synchronized PreguntaVista preguntaActual(String id) {
        Partida p = obtener(id);
        if (p.estado != EstadoPartida.EN_CURSO) {
            throw error(HttpStatus.CONFLICT, "La partida no está en curso");
        }
        Pregunta q = p.actual;
        List<String> respondieron = new ArrayList<>();
        for (Jugador j : p.jugadores) {
            if (p.respuestas.containsKey(j.id)) {
                respondieron.add(j.id);
            }
        }
        return new PreguntaVista(p.numero, p.totalReal, q.texto(), q.opciones(), q.categoria(),
                turno(p), respondieron, segundosRestantes(p));
    }

    public synchronized RespuestaResultado responder(String id, String token, RespuestaRequest req) {
        Partida p = obtener(id);
        if (p.estado != EstadoPartida.EN_CURSO) {
            throw error(HttpStatus.CONFLICT, "La partida no está en curso");
        }
        Jugador jugador = autenticar(p, token);
        if (req == null) {
            throw error(HttpStatus.BAD_REQUEST, "La opción es obligatoria");
        }
        if (p.preguntaCerrada) {
            throw error(HttpStatus.CONFLICT, "La pregunta ya fue cerrada");
        }
        if (p.respuestas.containsKey(jugador.id)) {
            throw error(HttpStatus.CONFLICT, "Ya respondiste esta pregunta");
        }
        if (p.modalidad == Modalidad.POR_TURNOS && !jugador.id.equals(turno(p))) {
            throw error(HttpStatus.CONFLICT, "No es tu turno");
        }
        Pregunta q = p.actual;
        if (req.opcion() < 0 || req.opcion() >= q.opciones().size()) {
            throw error(HttpStatus.BAD_REQUEST, "Opción inválida");
        }
        boolean correcta = req.opcion() == q.correcta();
        int puntos = correcta ? PUNTOS_ACIERTO : 0;
        jugador.puntos += puntos;
        p.respuestas.put(jugador.id, req.opcion());
        long tiempoMs = Duration.between(p.inicioPregunta, Instant.now()).toMillis();
        p.historialRespuestas.agregarAlFinal(new RegistroRespuesta(q.id(), jugador.id, jugador.nombre,
                req.opcion(), correcta, tiempoMs));
        boolean cerrar;
        if (p.tipo == TipoPartida.INDIVIDUAL || p.modalidad == Modalidad.POR_TURNOS) {
            cerrar = true;
        } else {
            cerrar = todosRespondieron(p);
        }
        if (cerrar) {
            cerrarPregunta(p, Instant.now());
        }
        cambio(p);
        boolean quedan = !p.pendientes.estaVacia();
        return new RespuestaResultado(correcta, q.correcta(), puntos, cerrar, quedan, puntuaciones(p));
    }

    public synchronized PartidaVista siguiente(String id, String token) {
        Partida p = obtener(id);
        if (p.estado != EstadoPartida.EN_CURSO) {
            throw error(HttpStatus.CONFLICT, "La partida no está en curso");
        }
        if (p.tipo == TipoPartida.MULTIJUGADOR) {
            verificarAnfitrion(p, token);
        } else {
            autenticar(p, token);
        }
        if (!p.preguntaCerrada) {
            throw error(HttpStatus.CONFLICT, "La pregunta actual aún no termina");
        }
        avanzar(p);
        cambio(p);
        return vista(p);
    }

    public synchronized Resultado resultados(String id) {
        String codigo = id == null ? "" : id.toUpperCase();
        Partida p = partidas.get(codigo);
        if (p != null) {
            if (actualizar(p)) {
                cambio(p);
            }
            if (p.estado != EstadoPartida.FINALIZADA) {
                throw error(HttpStatus.CONFLICT, "La partida aún no finaliza");
            }
        }
        Resultado encontrado = null;
        for (Resultado r : historial) {
            if (r.partidaId().equals(codigo)) {
                encontrado = r; // si el código se reutilizó, nos quedamos con el más reciente
            }
        }
        if (encontrado == null) {
            throw error(HttpStatus.NOT_FOUND, p == null ? "Partida no encontrada" : "Resultados no encontrados");
        }
        return encontrado;
    }

    public synchronized List<Resultado> historial() {
        return historial.aLista();
    }

    public synchronized PartidaVista saltarTurno(String id, String token) {
        Partida p = obtener(id);
        if (p.tipo != TipoPartida.MULTIJUGADOR || p.modalidad != Modalidad.POR_TURNOS) {
            throw error(HttpStatus.CONFLICT, "Solo se puede saltar el turno en partidas por turnos");
        }
        if (p.estado != EstadoPartida.EN_CURSO) {
            throw error(HttpStatus.CONFLICT, "La partida no está en curso");
        }
        verificarAnfitrion(p, token);
        if (p.preguntaCerrada) {
            throw error(HttpStatus.CONFLICT, "La pregunta ya fue cerrada");
        }
        cerrarPregunta(p, Instant.now());
        cambio(p);
        return vista(p);
    }

    public synchronized PartidaVista salir(String id, String token) {
        Partida p = obtener(id);
        if (p.estado == EstadoPartida.FINALIZADA) {
            throw error(HttpStatus.CONFLICT, "La partida ya finalizó");
        }
        Jugador jugador = autenticar(p, token);
        return retirar(p, jugador);
    }

    public synchronized PartidaVista expulsar(String id, String token, String jugadorId) {
        Partida p = obtener(id);
        if (p.tipo != TipoPartida.MULTIJUGADOR) {
            throw error(HttpStatus.CONFLICT, "La partida es individual");
        }
        if (p.estado == EstadoPartida.FINALIZADA) {
            throw error(HttpStatus.CONFLICT, "La partida ya finalizó");
        }
        verificarAnfitrion(p, token);
        if (jugadorId == null || jugadorId.equals(p.anfitrionId)) {
            throw error(HttpStatus.BAD_REQUEST, "El anfitrión no puede expulsarse; usa salir");
        }
        Jugador objetivo = p.jugadores.stream()
                .filter(j -> j.id.equals(jugadorId) && j.activo)
                .findFirst()
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Jugador no encontrado"));
        retirar(p, objetivo);
        return vista(p);
    }

    @Scheduled(fixedDelay = 1000)
    public synchronized void tick() {
        Instant ahora = Instant.now();
        for (Partida p : partidas.values()) {
            if (actualizar(p)) {
                cambio(p);
            }
            limpiarSiCaduca(p, ahora);
        }
    }

    /** Libera memoria: quita partidas terminadas hace rato o abandonadas. */
    private void limpiarSiCaduca(Partida p, Instant ahora) {
        boolean caduca;
        if (p.estado == EstadoPartida.FINALIZADA) {
            caduca = p.finalizadaEn != null && ahora.isAfter(p.finalizadaEn.plus(RETENCION_FINALIZADA));
        } else {
            caduca = ahora.isAfter(p.ultimaActividad.plus(INACTIVIDAD_MAXIMA));
        }
        if (caduca) {
            partidas.remove(p.id);
            notificador.cerrar(p.id);
        }
    }

    private List<Jugador> activos(Partida p) {
        List<Jugador> lista = new ArrayList<>();
        for (Jugador j : p.jugadores) {
            if (j.activo) {
                lista.add(j);
            }
        }
        return lista;
    }

    private boolean todosRespondieron(Partida p) {
        for (Jugador j : p.jugadores) {
            if (j.activo && !p.respuestas.containsKey(j.id)) {
                return false;
            }
        }
        return true;
    }

    private PartidaVista retirar(Partida p, Jugador jugador) {
        if (p.tipo == TipoPartida.INDIVIDUAL) {
            p.estado = EstadoPartida.FINALIZADA;
            PartidaVista vista = vista(p);
            partidas.remove(p.id);
            return vista;
        }
        if (p.estado == EstadoPartida.ESPERANDO) {
            p.jugadores.remove(jugador);
            if (p.jugadores.isEmpty()) {
                PartidaVista vista = vista(p);
                notificador.publicar(p.id, vista);
                notificador.cerrar(p.id);
                partidas.remove(p.id);
                return vista;
            }
            if (jugador.id.equals(p.anfitrionId)) {
                p.anfitrionId = p.jugadores.get(0).id;
            }
            cambio(p);
            return vista(p);
        }
        jugador.activo = false;
        p.turnos.eliminar(jugador.id);
        List<Jugador> restantes = activos(p);
        if (jugador.id.equals(p.anfitrionId) && !restantes.isEmpty()) {
            p.anfitrionId = restantes.get(0).id;
        }
        if (restantes.size() < 2) {
            finalizar(p);
        } else if (!p.preguntaCerrada) {
            boolean eraSuTurno = p.modalidad == Modalidad.POR_TURNOS && jugador.id.equals(p.turnoActualId);
            boolean completo = p.modalidad == Modalidad.TIEMPO_REAL && todosRespondieron(p);
            if (eraSuTurno || completo) {
                cerrarPregunta(p, Instant.now());
            }
        }
        cambio(p);
        return vista(p);
    }

    private boolean actualizar(Partida p) {
        if (p.estado != EstadoPartida.EN_CURSO || p.tipo != TipoPartida.MULTIJUGADOR) {
            return false;
        }
        Instant ahora = Instant.now();
        boolean hubo = false;
        if (!p.preguntaCerrada && p.segundosPorPregunta > 0
                && !ahora.isBefore(p.inicioPregunta.plusSeconds(p.segundosPorPregunta))) {
            cerrarPregunta(p, ahora);
            hubo = true;
        }
        if (p.preguntaCerrada && !ahora.isBefore(p.cierrePregunta.plusSeconds(PAUSA_ENTRE_PREGUNTAS))) {
            avanzar(p);
            hubo = true;
        }
        return hubo;
    }

    private void cambio(Partida p) {
        p.version++;
        p.ultimaActividad = Instant.now();
        notificador.publicar(p.id, vista(p));
    }

    /** Elige las preguntas al azar y las mete en la cola de pendientes. */
    private void prepararPreguntas(Partida p) {
        List<Pregunta> elegidas = banco.seleccionar(p.totalPreguntas, p.categorias, p.dificultad);
        if (elegidas.isEmpty()) {
            throw error(HttpStatus.CONFLICT, "No hay preguntas para los filtros indicados");
        }
        p.pendientes.limpiar();
        for (Pregunta q : elegidas) {
            p.pendientes.encolar(q);
        }
        p.totalReal = elegidas.size();
    }

    private void comenzar(Partida p) {
        p.estado = EstadoPartida.EN_CURSO;
        p.numero = 0;
        p.turnos.limpiar();
        for (Jugador j : activos(p)) {
            p.turnos.encolar(j.id);
        }
        iniciarPregunta(p);
    }

    private void iniciarPregunta(Partida p) {
        p.actual = p.pendientes.desencolar();
        p.numero++;
        p.respuestas.clear();
        p.preguntaCerrada = false;
        p.inicioPregunta = Instant.now();
        p.cierrePregunta = null;
        if (p.modalidad == Modalidad.POR_TURNOS) {
            // rotar() devuelve a quien le toca y lo manda al final de la cola circular
            p.turnoActualId = p.turnos.estaVacia() ? null : p.turnos.rotar();
        }
    }

    private void cerrarPregunta(Partida p, Instant ahora) {
        p.preguntaCerrada = true;
        p.cierrePregunta = ahora;
        p.jugadas.agregarAlFinal(p.actual);
    }

    private void avanzar(Partida p) {
        if (!p.pendientes.estaVacia()) {
            iniciarPregunta(p);
        } else {
            finalizar(p);
        }
    }

    private void finalizar(Partida p) {
        if (p.finalizadaEn != null) {
            return;
        }
        p.estado = EstadoPartida.FINALIZADA;
        p.finalizadaEn = Instant.now();
        // MergeSort propio: puntos de mayor a menor (estable: en empate se conserva el orden de ingreso)
        List<JugadorVista> clasificacion = Ordenamiento.mergeSort(puntuaciones(p),
                Comparator.comparingInt(JugadorVista::puntos).reversed());
        String ganador = clasificacion.isEmpty() ? null : clasificacion.get(0).nombre();
        Resultado resultado = new Resultado(p.id, p.tipo, p.modalidad, p.finalizadaEn, clasificacion, ganador);
        agregarHistorial(resultado);
        // Solo se encola: el guardado en MySQL lo hace otro hilo y no retrasa esta petición
        persistencia.encolar(EventoPartida.desde(p, resultado));
    }

    private void agregarHistorial(Resultado resultado) {
        historial.agregarAlFinal(resultado);
        while (historial.tamano() > MAX_HISTORIAL_EN_MEMORIA) {
            historial.eliminarPrimero();
        }
    }

    private String turno(Partida p) {
        if (p.modalidad != Modalidad.POR_TURNOS || p.estado != EstadoPartida.EN_CURSO) {
            return null;
        }
        return p.turnoActualId;
    }

    private long segundosRestantes(Partida p) {
        if (p.estado != EstadoPartida.EN_CURSO || p.preguntaCerrada || p.segundosPorPregunta <= 0
                || p.inicioPregunta == null) {
            return 0;
        }
        long transcurridos = Duration.between(p.inicioPregunta, Instant.now()).getSeconds();
        return Math.max(0, p.segundosPorPregunta - transcurridos);
    }

    private Jugador autenticar(Partida p, String token) {
        if (token == null || token.isBlank()) {
            throw error(HttpStatus.UNAUTHORIZED, "Falta el token del jugador");
        }
        byte[] recibido = token.getBytes(StandardCharsets.UTF_8);
        for (Jugador j : p.jugadores) {
            if (MessageDigest.isEqual(j.token.getBytes(StandardCharsets.UTF_8), recibido)) {
                if (!j.activo) {
                    throw error(HttpStatus.FORBIDDEN, "Ya no participas en esta partida");
                }
                return j;
            }
        }
        throw error(HttpStatus.UNAUTHORIZED, "Token de jugador inválido");
    }

    private void verificarAnfitrion(Partida p, String token) {
        Jugador j = autenticar(p, token);
        if (!j.id.equals(p.anfitrionId)) {
            throw error(HttpStatus.FORBIDDEN, "Solo el anfitrión puede realizar esta acción");
        }
    }

    private Jugador nuevoJugador(String nombre) {
        byte[] bytes = new byte[24];
        azar.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new Jugador(UUID.randomUUID().toString(), nombre, token);
    }

    private List<JugadorVista> puntuaciones(Partida p) {
        List<JugadorVista> lista = new ArrayList<>();
        for (Jugador j : p.jugadores) {
            lista.add(new JugadorVista(j.id, j.nombre, j.puntos, j.activo));
        }
        return lista;
    }

    private PartidaVista vista(Partida p) {
        Integer correcta = p.estado == EstadoPartida.EN_CURSO && p.preguntaCerrada && p.actual != null
                ? p.actual.correcta() : null;
        return new PartidaVista(p.id, p.tipo, p.modalidad, p.estado, p.anfitrionId, puntuaciones(p),
                p.estado == EstadoPartida.ESPERANDO ? 0 : p.numero, p.totalPreguntas, turno(p),
                p.preguntaCerrada, p.segundosPorPregunta, segundosRestantes(p), correcta, p.version, p.categorias, p.dificultad);
    }

    private Partida obtener(String id) {
        Partida p = id == null ? null : partidas.get(id.toUpperCase());
        if (p == null) {
            throw error(HttpStatus.NOT_FOUND, "Partida no encontrada");
        }
        if (actualizar(p)) {
            cambio(p);
        }
        return p;
    }

    private String generarCodigo() {
        String codigo;
        do {
            codigo = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        } while (partidas.containsKey(codigo));
        return codigo;
    }

    private List<String> normalizarCategorias(List<String> entrada) {
        List<String> resultado = new ArrayList<>();
        if (entrada == null) {
            return resultado;
        }
        List<String> validas = banco.categorias();
        for (String c : entrada) {
            if (c == null || c.isBlank()) {
                continue;
            }
            String limpio = c.trim();
            String encontrada = validas.stream()
                    .filter(v -> v.equalsIgnoreCase(limpio))
                    .findFirst()
                    .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Categoría inválida: " + limpio));
            if (!resultado.contains(encontrada)) {
                resultado.add(encontrada);
            }
        }
        return resultado;
    }

    private String normalizarDificultad(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            return "";
        }
        String d = entrada.trim().toLowerCase();
        if (!d.equals("easy") && !d.equals("medium") && !d.equals("hard")) {
            throw error(HttpStatus.BAD_REQUEST, "Dificultad inválida");
        }
        return d;
    }

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
}
