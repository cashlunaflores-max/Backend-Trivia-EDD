package com.trivia.estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TablaHashTest {

    @Test
    void poneryObtener() {
        TablaHash<String, Integer> tabla = new TablaHash<>();
        assertNull(tabla.poner("a", 1));
        assertEquals(1, tabla.obtener("a"));
        assertNull(tabla.obtener("b"));
        assertTrue(tabla.contiene("a"));
        assertFalse(tabla.contiene("b"));
    }

    @Test
    void ponerUnaClaveExistenteReemplazaElValor() {
        TablaHash<String, Integer> tabla = new TablaHash<>();
        tabla.poner("a", 1);
        assertEquals(1, tabla.poner("a", 2));
        assertEquals(2, tabla.obtener("a"));
        assertEquals(1, tabla.tamano());
    }

    @Test
    void eliminarQuitaLaEntrada() {
        TablaHash<Integer, String> tabla = new TablaHash<>();
        tabla.poner(1, "uno");
        tabla.poner(2, "dos");
        assertEquals("uno", tabla.eliminar(1));
        assertNull(tabla.obtener(1));
        assertNull(tabla.eliminar(99));
        assertEquals(1, tabla.tamano());
    }

    @Test
    void seRedimensionaYConservaTodosLosDatos() {
        TablaHash<Integer, Integer> tabla = new TablaHash<>();
        int capacidadInicial = tabla.capacidad();
        for (int i = 0; i < 1000; i++) {
            tabla.poner(i, i * 2);
        }
        assertTrue(tabla.capacidad() > capacidadInicial);
        assertEquals(1000, tabla.tamano());
        for (int i = 0; i < 1000; i++) {
            assertEquals(i * 2, tabla.obtener(i));
        }
        assertTrue(tabla.factorCarga() <= 0.75);
    }

    @Test
    void manejaColisionesDeHash() {
        // "Aa" y "BB" tienen el mismo hashCode en Java
        TablaHash<String, String> tabla = new TablaHash<>();
        tabla.poner("Aa", "primero");
        tabla.poner("BB", "segundo");
        assertEquals("primero", tabla.obtener("Aa"));
        assertEquals("segundo", tabla.obtener("BB"));
        assertEquals(2, tabla.tamano());
    }

    @Test
    void rechazaClavesNulas() {
        TablaHash<String, String> tabla = new TablaHash<>();
        assertThrows(IllegalArgumentException.class, () -> tabla.poner(null, "x"));
    }
}
