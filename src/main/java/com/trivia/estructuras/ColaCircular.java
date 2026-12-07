package com.trivia.estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Cola circular sobre un arreglo (buffer circular) que crece al llenarse.
 * Se usa para los turnos de los jugadores: rotar() saca al primero y lo vuelve a
 * poner al final, de modo que el turno pasa de uno en uno de forma cíclica.
 *
 * Complejidad: encolar (amortizado), desencolar, frente, rotar -> O(1);
 * eliminar, contiene -> O(n). Espacio: O(n).
 */
public class ColaCircular<T> {

    private static final int CAPACIDAD_INICIAL = 8;

    private Object[] buffer = new Object[CAPACIDAD_INICIAL];
    private int inicio;
    private int tamano;

    public void encolar(T dato) {
        if (tamano == buffer.length) {
            crecer();
        }
        buffer[(inicio + tamano) % buffer.length] = dato;
        tamano++;
    }

    public T desencolar() {
        if (tamano == 0) {
            throw new NoSuchElementException("La cola circular está vacía");
        }
        T dato = elemento(0);
        buffer[inicio] = null;
        inicio = (inicio + 1) % buffer.length;
        tamano--;
        return dato;
    }

    public T frente() {
        if (tamano == 0) {
            throw new NoSuchElementException("La cola circular está vacía");
        }
        return elemento(0);
    }

    /** Mueve el primer elemento al final y lo devuelve: es "el que tiene el turno". */
    public T rotar() {
        T dato = desencolar();
        encolar(dato);
        return dato;
    }

    /** Elimina la primera aparición de {@code dato} conservando el orden de los demás. */
    public boolean eliminar(T dato) {
        for (int i = 0; i < tamano; i++) {
            if (Objects.equals(elemento(i), dato)) {
                for (int k = i; k < tamano - 1; k++) {
                    buffer[(inicio + k) % buffer.length] = buffer[(inicio + k + 1) % buffer.length];
                }
                buffer[(inicio + tamano - 1) % buffer.length] = null;
                tamano--;
                return true;
            }
        }
        return false;
    }

    public boolean contiene(T dato) {
        for (int i = 0; i < tamano; i++) {
            if (Objects.equals(elemento(i), dato)) {
                return true;
            }
        }
        return false;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }

    public void limpiar() {
        buffer = new Object[CAPACIDAD_INICIAL];
        inicio = 0;
        tamano = 0;
    }

    public List<T> aLista() {
        List<T> copia = new ArrayList<>(tamano);
        for (int i = 0; i < tamano; i++) {
            copia.add(elemento(i));
        }
        return copia;
    }

    @SuppressWarnings("unchecked")
    private T elemento(int posicionLogica) {
        return (T) buffer[(inicio + posicionLogica) % buffer.length];
    }

    private void crecer() {
        Object[] nuevo = new Object[buffer.length * 2];
        for (int i = 0; i < tamano; i++) {
            nuevo[i] = buffer[(inicio + i) % buffer.length];
        }
        buffer = nuevo;
        inicio = 0;
    }
}
