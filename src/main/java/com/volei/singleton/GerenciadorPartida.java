package com.volei.singleton;

import com.volei.model.Partida;

import java.util.Objects;

public final class GerenciadorPartida {

    private static volatile GerenciadorPartida instancia;
    private Partida partidaAtual;

    private GerenciadorPartida() {
    }

    public static GerenciadorPartida getInstancia() {
        if (instancia == null) {
            synchronized (GerenciadorPartida.class) {
                if (instancia == null) {
                    instancia = new GerenciadorPartida();
                }
            }
        }
        return instancia;
    }

    public synchronized void iniciarNovaPartida(Partida partida) {
        this.partidaAtual = Objects.requireNonNull(partida, "A partida não pode ser nula.");
    }

    public synchronized Partida getPartidaAtual() {
        if (partidaAtual == null) {
            throw new IllegalStateException("Nenhuma partida foi iniciada.");
        }
        return partidaAtual;
    }

    public synchronized boolean possuiPartida() {
        return partidaAtual != null;
    }

    public synchronized void limparPartida() {
        this.partidaAtual = null;
    }
}
