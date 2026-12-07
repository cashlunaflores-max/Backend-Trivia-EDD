package com.trivia.estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Cola (FIFO) implementada con nodos enlazados.
 *
 * Complejidad: encolar, desencolar, frente -> O(1). Espacio: O(n).
 * No es segura entre hilos: quien la comparte debe sincronizar el acceso.
 */
public class Cola<T> {

    private static final class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int tamano;

    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (ultimo == null) {
            primero = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }
        ultimo = nuevo;
        tamano++;
    }

    public T desencolar() {
        if (primero == null) {
            throw new NoSuchElementException("La cola está vacía");
        }
        T dato = primero.dato;
        primero = primero.siguiente;
        if (primero == null) {
            ultimo = null;
        }
        tamano--;
        return dato;
    }

    /** Devuelve el primer elemento sin sacarlo. */
    public T frente() {
        if (primero == null) {
            throw new NoSuchElementException("La cola está vacía");
        }
        return primero.dato;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }

    public void limpiar() {
        primero = null;
        ultimo = null;
        tamano = 0;
    }

    public List<T> aLista() {
        List<T> copia = new ArrayList<>(tamano);
        for (Nodo<T> n = primero; n != null; n = n.siguiente) {
            copia.add(n.dato);
        }
        return copia;
    }
}
