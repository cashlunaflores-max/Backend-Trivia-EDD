package com.trivia.service;

import com.trivia.dto.Dtos.PartidaVista;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class NotificadorPartidas {

    private final Map<String, List<SseEmitter>> suscriptores = new ConcurrentHashMap<>();

    public SseEmitter suscribir(String partidaId, PartidaVista inicial) {
        SseEmitter emisor = new SseEmitter(1_800_000L);
        List<SseEmitter> lista = suscriptores.computeIfAbsent(partidaId, k -> new CopyOnWriteArrayList<>());
        lista.add(emisor);
        emisor.onCompletion(() -> lista.remove(emisor));
        emisor.onTimeout(() -> lista.remove(emisor));
        emisor.onError(e -> lista.remove(emisor));
        enviar(emisor, lista, inicial);
        return emisor;
    }

    public void publicar(String partidaId, PartidaVista vista) {
        List<SseEmitter> lista = suscriptores.get(partidaId);
        if (lista == null) {
            return;
        }
        for (SseEmitter emisor : lista) {
            enviar(emisor, lista, vista);
        }
    }

    public void cerrar(String partidaId) {
        List<SseEmitter> lista = suscriptores.remove(partidaId);
        if (lista == null) {
            return;
        }
        for (SseEmitter emisor : lista) {
            emisor.complete();
        }
    }

    private void enviar(SseEmitter emisor, List<SseEmitter> lista, PartidaVista vista) {
        try {
            emisor.send(SseEmitter.event().name("estado").data(vista, MediaType.APPLICATION_JSON));
        } catch (Exception e) {
            lista.remove(emisor);
            emisor.completeWithError(e);
        }
    }
}
