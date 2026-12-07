package com.trivia.estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ColaCircularTest {

    @Test
    void rotarEntregaLosTurnosDeFormaCiclica() {
        ColaCircular<String> turnos = new ColaCircular<>();
        turnos.encolar("ana");
        turnos.encolar("beto");
        turnos.encolar("carla");
        assertEquals("ana", turnos.rotar());
        assertEquals("beto", turnos.rotar());
        assertEquals("carla", turnos.rotar());
        assertEquals("ana", turnos.rotar());
        assertEquals(3, turnos.tamano());
    }

    @Test
    void eliminarConservaElOrdenDelResto() {
        ColaCircular<String> turnos = new ColaCircular<>();
        turnos.encolar("a");
        turnos.encolar("b");
        turnos.encolar("c");
        turnos.rotar(); // orden actual: b, c, a
        assertTrue(turnos.eliminar("c"));
        assertEquals(List.of("b", "a"), turnos.aLista());
        assertFalse(turnos.eliminar("zzz"));
        assertFalse(turnos.contiene("c"));
    }

    @Test
    void creceCuandoSeLlenaSinPerderElOrden() {
        ColaCircular<Integer> cola = new ColaCircular<>();
        for (int i = 0; i < 6; i++) {
            cola.encolar(i);
        }
        cola.desencolar();
        cola.desencolar();
        for (int i = 6; i < 20; i++) {
            cola.encolar(i);
        }
        assertEquals(18, cola.tamano());
        assertEquals(2, cola.frente());
        assertEquals(19, cola.aLista().get(17));
    }
}
