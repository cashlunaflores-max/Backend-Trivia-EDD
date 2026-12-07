package com.trivia.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class OrdenamientoTest {

    private record Jugador(String nombre, int puntos) {
    }

    @Test
    void mergeSortOrdenaYNoModificaLaOriginal() {
        List<Integer> original = List.of(5, 2, 9, 1, 5, 6);
        List<Integer> ordenada = Ordenamiento.mergeSort(original, Comparator.naturalOrder());
        assertEquals(List.of(1, 2, 5, 5, 6, 9), ordenada);
        assertEquals(List.of(5, 2, 9, 1, 5, 6), original);
    }

    @Test
    void mergeSortEsEstable() {
        List<Jugador> jugadores = List.of(
                new Jugador("ana", 10), new Jugador("beto", 20),
                new Jugador("carla", 10), new Jugador("dani", 20));
        List<Jugador> ordenados = Ordenamiento.mergeSort(jugadores,
                Comparator.comparingInt(Jugador::puntos).reversed());
        assertEquals(List.of("beto", "dani", "ana", "carla"),
                ordenados.stream().map(Jugador::nombre).toList());
    }

    @Test
    void mergeSortManejaListasVaciasYDeUnElemento() {
        assertEquals(List.of(), Ordenamiento.mergeSort(List.<Integer>of(), Comparator.naturalOrder()));
        assertEquals(List.of(7), Ordenamiento.mergeSort(List.of(7), Comparator.naturalOrder()));
    }

    @Test
    void quickSortOrdenaEnElLugar() {
        List<Integer> lista = new ArrayList<>(List.of(9, 3, 7, 1, 8, 2, 3));
        Ordenamiento.quickSort(lista, Comparator.naturalOrder());
        assertEquals(List.of(1, 2, 3, 3, 7, 8, 9), lista);
    }

    @Test
    void ambosAlgoritmosCoincidenConElOrdenDeJavaEnDatosAleatorios() {
        Random azar = new Random(42);
        List<Integer> datos = new ArrayList<>();
        for (int i = 0; i < 2000; i++) {
            datos.add(azar.nextInt(500));
        }
        List<Integer> esperado = new ArrayList<>(datos);
        Collections.sort(esperado);

        assertEquals(esperado, Ordenamiento.mergeSort(datos, Comparator.naturalOrder()));

        List<Integer> copia = new ArrayList<>(datos);
        Ordenamiento.quickSort(copia, Comparator.naturalOrder());
        assertEquals(esperado, copia);
    }
}
