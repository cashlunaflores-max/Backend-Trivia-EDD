package com.trivia.algoritmos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Algoritmos de ordenamiento implementados a mano (ambos recursivos).
 *
 * MergeSort: divide y vencerás. Tiempo O(n log n) en todos los casos, espacio O(n).
 *            Es estable: los elementos iguales conservan su orden original.
 * QuickSort: tiempo O(n log n) promedio, O(n^2) en el peor caso; espacio O(log n)
 *            de pila (en promedio). Ordena en el lugar y NO es estable.
 */
public final class Ordenamiento {

    private Ordenamiento() {
    }

    /** Devuelve una lista NUEVA ordenada; la original no se modifica. */
    public static <T> List<T> mergeSort(List<T> entrada, Comparator<? super T> comparador) {
        if (entrada.size() <= 1) {
            return new ArrayList<>(entrada);
        }
        int medio = entrada.size() / 2;
        List<T> izquierda = mergeSort(entrada.subList(0, medio), comparador);
        List<T> derecha = mergeSort(entrada.subList(medio, entrada.size()), comparador);
        return mezclar(izquierda, derecha, comparador);
    }

    private static <T> List<T> mezclar(List<T> izquierda, List<T> derecha, Comparator<? super T> comparador) {
        List<T> resultado = new ArrayList<>(izquierda.size() + derecha.size());
        int i = 0;
        int j = 0;
        while (i < izquierda.size() && j < derecha.size()) {
            if (comparador.compare(izquierda.get(i), derecha.get(j)) <= 0) {
                resultado.add(izquierda.get(i++));
            } else {
                resultado.add(derecha.get(j++));
            }
        }
        while (i < izquierda.size()) {
            resultado.add(izquierda.get(i++));
        }
        while (j < derecha.size()) {
            resultado.add(derecha.get(j++));
        }
        return resultado;
    }

    /** Ordena la lista EN EL LUGAR. Requiere acceso aleatorio (por ejemplo, ArrayList). */
    public static <T> void quickSort(List<T> lista, Comparator<? super T> comparador) {
        quickSort(lista, 0, lista.size() - 1, comparador);
    }

    private static <T> void quickSort(List<T> lista, int bajo, int alto, Comparator<? super T> comparador) {
        if (bajo >= alto) {
            return;
        }
        int pivote = particionar(lista, bajo, alto, comparador);
        quickSort(lista, bajo, pivote - 1, comparador);
        quickSort(lista, pivote + 1, alto, comparador);
    }

    /** Partición de Lomuto usando como pivote el elemento central. */
    private static <T> int particionar(List<T> lista, int bajo, int alto, Comparator<? super T> comparador) {
        intercambiar(lista, bajo + (alto - bajo) / 2, alto);
        T pivote = lista.get(alto);
        int i = bajo - 1;
        for (int j = bajo; j < alto; j++) {
            if (comparador.compare(lista.get(j), pivote) <= 0) {
                i++;
                intercambiar(lista, i, j);
            }
        }
        intercambiar(lista, i + 1, alto);
        return i + 1;
    }

    private static <T> void intercambiar(List<T> lista, int a, int b) {
        T temporal = lista.get(a);
        lista.set(a, lista.get(b));
        lista.set(b, temporal);
    }
}
