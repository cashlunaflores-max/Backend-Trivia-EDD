package com.trivia.estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class ListaEnlazadaTest {

    @Test
    void agregaAlFinalYAlInicioConservandoElOrden() {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        lista.agregarAlFinal("b");
        lista.agregarAlFinal("c");
        lista.agregarAlInicio("a");
        assertEquals(List.of("a", "b", "c"), lista.aLista());
        assertEquals(3, lista.tamano());
    }

    @Test
    void obtenerDevuelveElElementoPorPosicion() {
        ListaEnlazada<Integer> lista = new ListaEnlazada<>();
        lista.agregarAlFinal(10);
        lista.agregarAlFinal(20);
        assertEquals(20, lista.obtener(1));
        assertThrows(IndexOutOfBoundsException.class, () -> lista.obtener(2));
    }

    @Test
    void eliminarQuitaSoloLaPrimeraAparicionYActualizaLaCola() {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        lista.agregarAlFinal("a");
        lista.agregarAlFinal("b");
        lista.agregarAlFinal("a");
        assertTrue(lista.eliminar("a"));
        assertEquals(List.of("b", "a"), lista.aLista());
        assertTrue(lista.eliminar("a"));
        lista.agregarAlFinal("z");
        assertEquals(List.of("b", "z"), lista.aLista());
        assertFalse(lista.eliminar("x"));
    }

    @Test
    void eliminarPrimeroVaciaLaListaYLuegoLanzaExcepcion() {
        ListaEnlazada<String> lista = new ListaEnlazada<>();
        lista.agregarAlFinal("x");
        assertEquals("x", lista.eliminarPrimero());
        assertTrue(lista.estaVacia());
        assertThrows(NoSuchElementException.class, lista::eliminarPrimero);
        lista.agregarAlFinal("y");
        assertEquals(List.of("y"), lista.aLista());
    }

    @Test
    void sePuedeRecorrerConForEach() {
        ListaEnlazada<Integer> lista = new ListaEnlazada<>();
        for (int i = 1; i <= 4; i++) {
            lista.agregarAlFinal(i);
        }
        int suma = 0;
        for (int n : lista) {
            suma += n;
        }
        assertEquals(10, suma);
    }
}
