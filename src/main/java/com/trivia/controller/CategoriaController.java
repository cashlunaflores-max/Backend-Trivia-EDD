package com.trivia.controller;

import com.trivia.dto.Dtos.CategoriaVista;
import com.trivia.service.BancoPreguntas;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final BancoPreguntas banco;

    public CategoriaController(BancoPreguntas banco) {
        this.banco = banco;
    }

    @GetMapping
    public List<CategoriaVista> listar() {
        return banco.categorias().stream().map(c -> new CategoriaVista(c, c)).toList();
    }
}
