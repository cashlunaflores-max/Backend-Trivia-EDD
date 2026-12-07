package com.trivia.estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArbolBinarioBusquedaTest {

    private ArbolBinarioBusqueda<Integer> arbolDe(int... valores) {
        ArbolBinarioBusqueda<Integer> arbol = new ArbolBinarioBusqueda<>(Comparator.naturalOrder());
        for (int v : valores) {
            arbol.insertar(v);
        }
        return arbol;
    }

    @Test
    void elRecorridoInordenEntregaLosDatosOrdenados() {
        ArbolBinarioBusqueda<Integer> arbol = arbolDe(50, 30, 70, 20, 40, 60, 80);
        assertEquals(List.of(20, 30, 40, 50, 60, 70, 80), arbol.aListaInorden());
    }

    @Test
    void noInsertaDuplicados() {
        ArbolBinarioBusqueda<Integer> arbol = arbolDe(5, 3, 8);
        assertFalse(arbol.insertar(3));
        assertEquals(3, arbol.tamano());
    }

    @Test
    void buscaElementosExistentesYDevuelveNullSiNoEstan() {
        ArbolBinarioBusqueda<Integer> arbol = arbolDe(5, 3, 8, 1);
        assertEquals(8, arbol.buscar(8));
        assertNull(arbol.buscar(99));
    }

    @Test
    void calculaLaAltura() {
        assertEquals(0, arbolDe().altura());
        assertEquals(3, arbolDe(50, 30, 70, 20, 40, 60, 80).altura());
        assertEquals(4, arbolDe(1, 2, 3, 4).altura()); // árbol degenerado
        assertTrue(arbolDe().estaVacio());
    }

    @Test
    void comparaCadenasSinImportarMayusculas() {
        ArbolBinarioBusqueda<String> arbol = new ArbolBinarioBusqueda<>(String.CASE_INSENSITIVE_ORDER);
        arbol.insertar("Historia");
        assertFalse(arbol.insertar("HISTORIA"));
        assertEquals("Historia", arbol.buscar("historia"));
    }
}
