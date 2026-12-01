package com.volei.builder;

import com.volei.model.Equipe;
import com.volei.model.Partida;
import com.volei.observer.ObservadorPartida;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PartidaBuilder {

    private String nomeEquipe1;
    private String nomeEquipe2;
    private final List<ObservadorPartida> observadores = new ArrayList<>();

    public PartidaBuilder comEquipe1(String nomeEquipe1) {
        this.nomeEquipe1 = nomeEquipe1;
        return this;
    }

    public PartidaBuilder comEquipe2(String nomeEquipe2) {
        this.nomeEquipe2 = nomeEquipe2;
        return this;
    }

    public PartidaBuilder comObservador(ObservadorPartida observador) {
        this.observadores.add(Objects.requireNonNull(observador, "O observador não pode ser nulo."));
        return this;
    }

    public Partida build() {
        String nome1 = validarNomeEquipe(nomeEquipe1, "primeira");
        String nome2 = validarNomeEquipe(nomeEquipe2, "segunda");

        if (nome1.equalsIgnoreCase(nome2)) {
            throw new IllegalArgumentException("Os nomes das duas equipes não podem ser iguais.");
        }

        Partida partida = new Partida(new Equipe(nome1), new Equipe(nome2));
        for (ObservadorPartida observador : observadores) {
            partida.adicionarObservador(observador);
        }
        return partida;
    }

    private String validarNomeEquipe(String nome, String ordem) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da " + ordem + " equipe não pode estar vazio.");
        }
        return nome.trim();
    }
}
