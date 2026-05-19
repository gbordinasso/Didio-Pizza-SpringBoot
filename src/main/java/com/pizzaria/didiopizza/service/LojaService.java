package com.pizzaria.didiopizza.service;

import com.pizzaria.didiopizza.repository.LojaRepository;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.pizzaria.didiopizza.repository.LojaRepository;

@Service
public class LojaService {
    private final LojaRepository repo;

    public LojaService(LojaRepository repo) {
        this.repo = repo;
    }

    public void verificarLojaAberta() {
        var l = repo.buscarStatusLoja();
        if (l == null || !Boolean.TRUE.equals(l.get("aberta")))
            throw new RuntimeException("Loja está fechada.");
    }

    public Map<String, Object> verificarStatusLoja() {
        var l = repo.buscarStatusLoja();
        return Map.of("aberta", l != null && Boolean.TRUE.equals(l.get("aberta")));
    }

    public void abrirLoja() {
        if (repo.alterarStatusLoja(true) == 0)
            throw new RuntimeException("Erro ao abrir loja.");
    }

    public void fecharLoja() {
        if (repo.alterarStatusLoja(false) == 0)
            throw new RuntimeException("Erro ao fechar loja.");
    }
}
