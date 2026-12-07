package com.trivia.service;

import com.trivia.estructuras.Cola;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Guarda las partidas finalizadas en la base de datos SIN bloquear la API.
 *
 * El juego llama a encolar(), que solo añade un elemento a una Cola en memoria (O(1), sin
 * tocar la base de datos). Un hilo propio saca los eventos de la cola de uno en uno y los
 * guarda. Si la base de datos falla, el evento se queda en la cola y se reintenta cada 5 s (hasta 60 veces).
 *
 * Nota: si el servidor se apaga de golpe, los eventos aún no guardados se pierden.
 */
@Component
public class PersistenciaAsincrona {

    private static final Logger LOG = LoggerFactory.getLogger(PersistenciaAsincrona.class);
    private static final long ESPERA_REINTENTO_MS = 5_000;
    private static final int MAX_INTENTOS = 60;

    private final AlmacenResultados almacen;
    private final Cola<EventoPartida> cola = new Cola<>();
    private final Object candado = new Object();
    private volatile boolean activo = true;
    private Thread hilo;

    public PersistenciaAsincrona(AlmacenResultados almacen) {
        this.almacen = almacen;
    }

    @PostConstruct
    void iniciar() {
        hilo = new Thread(this::bucle, "persistencia-trivia");
        hilo.setDaemon(true);
        hilo.start();
    }

    @PreDestroy
    void detener() {
        activo = false;
        synchronized (candado) {
            candado.notifyAll();
        }
        try {
            hilo.join(5_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Se llama desde la lógica del juego: no espera a la base de datos. */
    public void encolar(EventoPartida evento) {
        synchronized (candado) {
            cola.encolar(evento);
            candado.notifyAll();
        }
    }

    public int pendientes() {
        synchronized (candado) {
            return cola.tamano();
        }
    }

    private void bucle() {
        int fallos = 0;
        while (true) {
            EventoPartida evento;
            synchronized (candado) {
                while (cola.estaVacia()) {
                    if (!activo) {
                        return;
                    }
                    try {
                        candado.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                evento = cola.frente();
            }
            try {
                almacen.guardar(evento);
                synchronized (candado) {
                    cola.desencolar();
                }
                fallos = 0;
            } catch (Exception e) {
                fallos++;
                LOG.warn("No se pudo guardar la partida {} (intento {}): {}", evento.codigo(), fallos, e.getMessage());
                if (!activo) {
                    return;
                }
                if (fallos >= MAX_INTENTOS) {
                    // Evita que un evento imposible de guardar bloquee la cola para siempre
                    LOG.error("Se descarta la partida {} tras {} intentos fallidos", evento.codigo(), fallos);
                    synchronized (candado) {
                        cola.desencolar();
                    }
                    fallos = 0;
                } else {
                    dormir();
                }
            }
        }
    }

    private void dormir() {
        try {
            Thread.sleep(ESPERA_REINTENTO_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
