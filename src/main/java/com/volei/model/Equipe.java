package com.volei.model;

public class Equipe {

    private final String nome;
    private int pontosSetAtual;
    private int setsVencidos;

    public Equipe(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da equipe não pode ser vazio.");
        }
        this.nome = nome.trim();
        this.pontosSetAtual = 0;
        this.setsVencidos = 0;
    }

    public String getNome() {
        return nome;
    }

    public int getPontosSetAtual() {
        return pontosSetAtual;
    }

    public int getSetsVencidos() {
        return setsVencidos;
    }

    public void adicionarPonto() {
        this.pontosSetAtual++;
    }

    public void zerarPontosSet() {
        this.pontosSetAtual = 0;
    }

    public void adicionarSetVencido() {
        this.setsVencidos++;
    }
}
