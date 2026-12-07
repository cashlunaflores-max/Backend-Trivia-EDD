package com.trivia.service;

import com.trivia.model.PreguntaEntity;
import com.trivia.repository.PreguntaRepository;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Utilidades para probar los servicios sin base de datos ni Spring. */
final class PruebasUtil {

    private PruebasUtil() {
    }

    /** Crea un repositorio falso: cada método se responde con la función indicada (o null si no está). */
    @SuppressWarnings("unchecked")
    static <T> T repositorio(Class<T> tipo, Map<String, Function<Object[], Object>> metodos) {
        return (T) Proxy.newProxyInstance(tipo.getClassLoader(), new Class<?>[]{tipo}, (proxy, metodo, args) -> {
            Function<Object[], Object> f = metodos.get(metodo.getName());
            return f == null ? null : f.apply(args == null ? new Object[0] : args);
        });
    }

    /** 12 preguntas: categorías Historia/Ciencia/Arte, dificultad alterna easy/hard, ids del 1 al 12. */
    static BancoPreguntas bancoDePrueba() {
        List<PreguntaEntity> entidades = new ArrayList<>();
        String[] categorias = {"Historia", "Ciencia", "Arte"};
        for (int i = 1; i <= 12; i++) {
            PreguntaEntity e = new PreguntaEntity("Pregunta " + i, "A", "B", "C", "D", i % 4,
                    categorias[i % 3], i % 2 == 0 ? "easy" : "hard");
            asignarId(e, i);
            entidades.add(e);
        }
        PreguntaRepository repo = repositorio(PreguntaRepository.class, Map.of("findAll", a -> entidades));
        return new BancoPreguntas(new IndicePreguntas(repo));
    }

    private static void asignarId(PreguntaEntity entidad, long id) {
        try {
            Field campo = PreguntaEntity.class.getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
