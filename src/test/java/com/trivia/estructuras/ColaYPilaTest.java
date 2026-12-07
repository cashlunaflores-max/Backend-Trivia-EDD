package com.trivia.estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class ColaYPilaTest {

    @Test
    void laColaSigueElOrdenFifo() {
        Cola<String> cola = new Cola<>();
        cola.encolar("uno");
        cola.encolar("dos");
        cola.encolar("tres");
        assertEquals("uno", cola.frente());
        assertEquals("uno", cola.desencolar());
        assertEquals("dos", cola.desencolar());
        assertEquals(1, cola.tamano());
        assertEquals("tres", cola.desencolar());
        assertTrue(cola.estaVacia());
        assertThrows(NoSuchElementException.class, cola::desencolar);
    }

    @Test
    void laColaFuncionaDespuesDeVaciarse() {
        Cola<Integer> cola = new Cola<>();
        cola.encolar(1);
        cola.desencolar();
        cola.encolar(2);
        assertEquals(List.of(2), cola.aLista());
    }

    @Test
    void laPilaSigueElOrdenLifo() {
        Pila<Integer> pila = new Pila<>();
        pila.apilar(1);
        pila.apilar(2);
        pila.apilar(3);
        assertEquals(3, pila.cima());
        assertEquals(3, pila.desapilar());
        assertEquals(2, pila.desapilar());
        assertEquals(1, pila.desapilar());
        assertTrue(pila.estaVacia());
        assertThrows(NoSuchElementException.class, pila::desapilar);
    }
}
