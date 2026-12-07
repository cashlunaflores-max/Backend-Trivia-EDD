package com.trivia.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Valida la cabecera X-Admin-Key. Antes esta lógica estaba dentro de PreguntaController. */
@Component
public class AdminGuard {

    private final String claveAdmin;

    public AdminGuard(@Value("${trivia.admin.key:}") String claveAdmin) {
        this.claveAdmin = claveAdmin;
    }

    public void exigir(String clave) {
        if (claveAdmin == null || claveAdmin.isBlank() || clave == null
                || !MessageDigest.isEqual(claveAdmin.getBytes(StandardCharsets.UTF_8), clave.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Clave de administrador requerida o inválida");
        }
    }
}
