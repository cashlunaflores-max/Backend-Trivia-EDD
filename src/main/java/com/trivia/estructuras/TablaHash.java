package com.trivia.estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Tabla hash con encadenamiento separado (cada casilla guarda una lista de entradas).
 * Se redimensiona al doble cuando el factor de carga supera 0.75.
 *
 * Complejidad promedio: poner, obtener, eliminar -> O(1); peor caso O(n).
 * Redimensionar -> O(n) (amortizado O(1) por inserción). Espacio: O(n).
 */
public class TablaHash<K, V> {

    private static final int CAPACIDAD_INICIAL = 16;
    private static final double FACTOR_CARGA_MAXIMO = 0.75;

    private static final class Entrada<K, V> {
        private final K clave;
        private V valor;
        private Entrada<K, V> siguiente;

        private Entrada(K clave, V valor, Entrada<K, V> siguiente) {
            this.clave = clave;
            this.valor = valor;
            this.siguiente = siguiente;
        }
    }

    private Entrada<K, V>[] tabla;
    private int tamano;

    public TablaHash() {
        tabla = crearTabla(CAPACIDAD_INICIAL);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <K, V> Entrada<K, V>[] crearTabla(int capacidad) {
        return (Entrada<K, V>[]) new Entrada[capacidad];
    }

    /** Inserta o reemplaza. Devuelve el valor anterior (o null si la clave era nueva). */
    public V poner(K clave, V valor) {
        if (clave == null) {
            throw new IllegalArgumentException("La clave no puede ser nula");
        }
        int i = indice(clave, tabla.length);
        for (Entrada<K, V> e = tabla[i]; e != null; e = e.siguiente) {
            if (e.clave.equals(clave)) {
                V anterior = e.valor;
                e.valor = valor;
                return anterior;
            }
        }
        tabla[i] = new Entrada<>(clave, valor, tabla[i]);
        tamano++;
        if (tamano > tabla.length * FACTOR_CARGA_MAXIMO) {
            redimensionar();
        }
        return null;
    }

    /** Devuelve el valor asociado o null si no existe. */
    public V obtener(K clave) {
        if (clave == null) {
            return null;
        }
        for (Entrada<K, V> e = tabla[indice(clave, tabla.length)]; e != null; e = e.siguiente) {
            if (e.clave.equals(clave)) {
                return e.valor;
            }
        }
        return null;
    }

    public boolean contiene(K clave) {
        if (clave == null) {
            return false;
        }
        for (Entrada<K, V> e = tabla[indice(clave, tabla.length)]; e != null; e = e.siguiente) {
            if (e.clave.equals(clave)) {
                return true;
            }
        }
        return false;
    }

    /** Elimina la clave y devuelve su valor (o null si no estaba). */
    public V eliminar(K clave) {
        if (clave == null) {
            return null;
        }
        int i = indice(clave, tabla.length);
        Entrada<K, V> previa = null;
        for (Entrada<K, V> e = tabla[i]; e != null; e = e.siguiente) {
            if (e.clave.equals(clave)) {
                if (previa == null) {
                    tabla[i] = e.siguiente;
                } else {
                    previa.siguiente = e.siguiente;
                }
                tamano--;
                return e.valor;
            }
            previa = e;
        }
        return null;
    }

    public int tamano() {
        return tamano;
    }

    public int capacidad() {
        return tabla.length;
    }

    public double factorCarga() {
        return (double) tamano / tabla.length;
    }

    public void paraCada(BiConsumer<? super K, ? super V> accion) {
        for (Entrada<K, V> cabeza : tabla) {
            for (Entrada<K, V> e = cabeza; e != null; e = e.siguiente) {
                accion.accept(e.clave, e.valor);
            }
        }
    }

    public List<V> valores() {
        List<V> lista = new ArrayList<>(tamano);
        paraCada((k, v) -> lista.add(v));
        return lista;
    }

    public List<K> claves() {
        List<K> lista = new ArrayList<>(tamano);
        paraCada((k, v) -> lista.add(k));
        return lista;
    }

    private void redimensionar() {
        Entrada<K, V>[] vieja = tabla;
        Entrada<K, V>[] nueva = crearTabla(vieja.length * 2);
        for (Entrada<K, V> cabeza : vieja) {
            Entrada<K, V> e = cabeza;
            while (e != null) {
                Entrada<K, V> siguiente = e.siguiente;
                int i = indice(e.clave, nueva.length);
                e.siguiente = nueva[i];
                nueva[i] = e;
                e = siguiente;
            }
        }
        tabla = nueva;
    }

    private static int indice(Object clave, int capacidad) {
        int h = clave.hashCode();
        h ^= (h >>> 16);
        return (h & 0x7fffffff) % capacidad;
    }
}
