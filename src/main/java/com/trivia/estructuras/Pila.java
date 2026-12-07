package com.trivia.estructuras;

import java.util.NoSuchElementException;

/**
 * Pila (LIFO) implementada con nodos enlazados.
 *
 * Complejidad: apilar, desapilar, cima -> O(1). Espacio: O(n).
 */
public class Pila<T> {

    private static final class Nodo<T> {
        private final T dato;
        private final Nodo<T> debajo;

        private Nodo(T dato, Nodo<T> debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    private Nodo<T> tope;
    private int tamano;

    public void apilar(T dato) {
        tope = new Nodo<>(dato, tope);
        tamano++;
    }

    public T desapilar() {
        if (tope == null) {
            throw new NoSuchElementException("La pila está vacía");
        }
        T dato = tope.dato;
        tope = tope.debajo;
        tamano--;
        return dato;
    }

    public T cima() {
        if (tope == null) {
            throw new NoSuchElementException("La pila está vacía");
        }
        return tope.dato;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }
}
