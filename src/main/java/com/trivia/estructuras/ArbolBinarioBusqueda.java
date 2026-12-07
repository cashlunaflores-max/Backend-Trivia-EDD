package com.trivia.estructuras;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Árbol binario de búsqueda (sin balanceo). Todas las operaciones son recursivas.
 * Los elementos "iguales" según el comparador se consideran el mismo (no hay duplicados).
 *
 * Complejidad: insertar, buscar -> O(h), con h = altura (O(log n) si está equilibrado,
 * O(n) en el peor caso). Recorrido inorden -> O(n). Espacio: O(n) y O(h) de pila recursiva.
 */
public class ArbolBinarioBusqueda<T> {

    private static final class Nodo<T> {
        private final T dato;
        private Nodo<T> izquierdo;
        private Nodo<T> derecho;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    private final Comparator<? super T> comparador;
    private Nodo<T> raiz;
    private int tamano;

    public ArbolBinarioBusqueda(Comparator<? super T> comparador) {
        this.comparador = comparador;
    }

    /** Inserta el dato. Devuelve false si ya había uno equivalente. */
    public boolean insertar(T dato) {
        int antes = tamano;
        raiz = insertar(raiz, dato);
        return tamano > antes;
    }

    private Nodo<T> insertar(Nodo<T> nodo, T dato) {
        if (nodo == null) {
            tamano++;
            return new Nodo<>(dato);
        }
        int c = comparador.compare(dato, nodo.dato);
        if (c < 0) {
            nodo.izquierdo = insertar(nodo.izquierdo, dato);
        } else if (c > 0) {
            nodo.derecho = insertar(nodo.derecho, dato);
        }
        return nodo;
    }

    /** Devuelve el elemento equivalente a {@code clave} o null si no existe. */
    public T buscar(T clave) {
        return buscar(raiz, clave);
    }

    private T buscar(Nodo<T> nodo, T clave) {
        if (nodo == null) {
            return null;
        }
        int c = comparador.compare(clave, nodo.dato);
        if (c == 0) {
            return nodo.dato;
        }
        return c < 0 ? buscar(nodo.izquierdo, clave) : buscar(nodo.derecho, clave);
    }

    /** Recorre en orden (izquierda, nodo, derecha): entrega los elementos ordenados. */
    public void recorrerInorden(Consumer<? super T> accion) {
        inorden(raiz, accion);
    }

    private void inorden(Nodo<T> nodo, Consumer<? super T> accion) {
        if (nodo == null) {
            return;
        }
        inorden(nodo.izquierdo, accion);
        accion.accept(nodo.dato);
        inorden(nodo.derecho, accion);
    }

    public List<T> aListaInorden() {
        List<T> lista = new ArrayList<>(tamano);
        recorrerInorden(lista::add);
        return lista;
    }

    /** Altura del árbol: número de niveles (0 si está vacío). */
    public int altura() {
        return altura(raiz);
    }

    private int altura(Nodo<T> nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacio() {
        return tamano == 0;
    }
}
