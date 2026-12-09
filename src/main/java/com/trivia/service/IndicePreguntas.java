package com.trivia.service;

import com.trivia.dto.EstadisticasDtos.CategoriaEstructura;
import com.trivia.estructuras.ArbolBinarioBusqueda;
import com.trivia.estructuras.ListaEnlazada;
import com.trivia.estructuras.TablaHash;
import com.trivia.model.Pregunta;
import com.trivia.model.PreguntaEntity;
import com.trivia.repository.PreguntaRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Copia de las preguntas en memoria, organizada con estructuras propias:
 * - TablaHash: id de pregunta -> pregunta (búsqueda O(1)).
 * - ArbolBinarioBusqueda: una rama por categoría (ordenadas alfabéticamente); cada nodo guarda
 *   una ListaEnlazada con las preguntas de esa categoría.
 *
 * La "instantánea" es inmutable una vez construida, por eso se puede leer desde varios hilos
 * sin bloqueos. Se reconstruye cuando el admin crea/elimina preguntas y cada 10 minutos.
 * Así las partidas no consultan la base de datos para elegir preguntas.
 */
@Component
public class IndicePreguntas {

    private static final long VIDA_MS = Duration.ofMinutes(10).toMillis();
    private static final Comparator<NodoCategoria> POR_NOMBRE =
            Comparator.comparing((NodoCategoria n) -> n.nombre, String.CASE_INSENSITIVE_ORDER);

    private final PreguntaRepository repositorio;
    private final AtomicLong version = new AtomicLong();
    private volatile Instantanea actual;

    public IndicePreguntas(PreguntaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public Instantanea obtener() {
        Instantanea s = actual;
        if (s != null && !s.caducada()) {
            return s;
        }
        return reconstruir();
    }

    /** Marca el índice como desactualizado; se reconstruye en la próxima lectura. */
    public void invalidar() {
        version.incrementAndGet();
        actual = null;
    }

    private synchronized Instantanea reconstruir() {
        Instantanea s = actual;
        if (s != null && !s.caducada()) {
            return s;
        }
        long versionAntes = version.get();
        Instantanea nueva = construir();
        if (version.get() == versionAntes) {
            actual = nueva;
        }
        return nueva;
    }

    private Instantanea construir() {
        List<PreguntaEntity> entidades = repositorio.findAll();
        TablaHash<Long, Pregunta> porId = new TablaHash<>();
        ArbolBinarioBusqueda<NodoCategoria> arbol = new ArbolBinarioBusqueda<>(POR_NOMBRE);
        for (PreguntaEntity e : entidades) {
            Pregunta q = new Pregunta(e.getId().intValue(), e.getTexto(), e.getOpciones(), e.getCorrecta(),
                    e.getCategoria(), e.getDificultad());
            porId.poner(e.getId(), q);
            NodoCategoria nodo = arbol.buscar(new NodoCategoria(e.getCategoria()));
            if (nodo == null) {
                nodo = new NodoCategoria(e.getCategoria());
                arbol.insertar(nodo);
            }
            nodo.preguntas.agregarAlFinal(q);
        }
        return new Instantanea(porId, arbol, entidades.size());
    }

    /** Nodo del árbol: una categoría y sus preguntas. */
    public static final class NodoCategoria {
        public final String nombre;
        public final ListaEnlazada<Pregunta> preguntas = new ListaEnlazada<>();

        NodoCategoria(String nombre) {
            this.nombre = nombre;
        }
    }

    /** Vista inmutable de las preguntas en un momento dado. */
    public static final class Instantanea {
        private final TablaHash<Long, Pregunta> porId;
        private final ArbolBinarioBusqueda<NodoCategoria> arbol;
        private final int total;
        private final long creadaEn = System.currentTimeMillis();

        private Instantanea(TablaHash<Long, Pregunta> porId, ArbolBinarioBusqueda<NodoCategoria> arbol, int total) {
            this.porId = porId;
            this.arbol = arbol;
            this.total = total;
        }

        /** Un índice vacío nunca se considera válido: puede haberse construido antes de cargar las preguntas iniciales. */
        boolean caducada() {
            return total == 0 || System.currentTimeMillis() - creadaEn > VIDA_MS;
        }

        public Pregunta buscar(long id) {
            return porId.obtener(id);
        }

        /** Categorías en orden alfabético (recorrido inorden del árbol). */
        public List<String> categorias() {
            List<String> nombres = new ArrayList<>();
            arbol.recorrerInorden(n -> nombres.add(n.nombre));
            return nombres;
        }

        /** Preguntas que cumplen los filtros (listas vacías o texto vacío = sin filtro). */
        public List<Pregunta> filtrar(List<String> categorias, String dificultad) {
                List<Pregunta> resultado = new ArrayList<>();

                // CASO 1: no se especificó categoría → todas (recorrido alfabético)
                if (categorias == null || categorias.isEmpty()) {
                    arbol.recorrerInorden(nodo -> agregarSiCoincide(nodo, dificultad, resultado));
                    return resultado;
                }

                // CASO 2: se especificaron categorías → ir directo a cada una con buscar
                Set<String> yaPedidas = new HashSet<>();
                for (String cat : categorias) {
                    if (cat == null) continue;
                    String clave = cat.trim();
                    if (clave.isEmpty() || !yaPedidas.add(clave.toLowerCase(Locale.ROOT))) continue;

                    NodoCategoria nodo = arbol.buscar(new NodoCategoria(clave));   // ← buscar O(log C)
                    if (nodo == null) continue;                                    // categoría inexistente
                    agregarSiCoincide(nodo, dificultad, resultado);
                }
                return resultado;
            }

            /** Añade las preguntas del nodo que cumplen el filtro de dificultad. */
            private static void agregarSiCoincide(NodoCategoria nodo, String dificultad, List<Pregunta> resultado) {
                for (Pregunta q : nodo.preguntas) {
                    if (dificultad.isEmpty() || dificultad.equals(q.dificultad())) {
                        resultado.add(q);
                    }
                }
            }

        public List<CategoriaEstructura> resumenCategorias() {
            List<CategoriaEstructura> resumen = new ArrayList<>();
            arbol.recorrerInorden(nodo -> {
                int easy = 0;
                int medium = 0;
                int hard = 0;
                for (Pregunta q : nodo.preguntas) {
                    switch (q.dificultad()) {
                        case "easy" -> easy++;
                        case "medium" -> medium++;
                        case "hard" -> hard++;
                        default -> {
                        }
                    }
                }
                resumen.add(new CategoriaEstructura(nodo.nombre, nodo.preguntas.tamano(), easy, medium, hard));
            });
            return resumen;
        }

        public int total() {
            return total;
        }

        public int alturaArbol() {
            return arbol.altura();
        }

        public int tamanoTabla() {
            return porId.tamano();
        }

        public int capacidadTabla() {
            return porId.capacidad();
        }

        public double factorCarga() {
            return porId.factorCarga();
        }
    }
}
