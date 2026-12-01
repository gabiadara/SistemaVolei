package com.volei.model;

import com.volei.observer.ObservadorPartida;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Partida {

    private static final int PONTOS_SET_REGULAR = 25;
    private static final int PONTOS_QUINTO_SET = 15;
    private static final int DIFERENCA_MINIMA = 2;
    private static final int SETS_PARA_VENCER = 3;

    private final Equipe equipe1;
    private final Equipe equipe2;
    private int setAtual;
    private boolean encerrada;
    private Equipe vencedora;
    private final List<ResultadoSet> historicoSets;
    private final List<ObservadorPartida> observadores;

    public record ResultadoSet(int numeroSet, int pontosEquipe1, int pontosEquipe2, String vencedora) {
    }

    public record ResultadoPonto(boolean setFinalizado, ResultadoSet resultadoSet, boolean partidaEncerrada) {
    }

    public Partida(Equipe equipe1, Equipe equipe2) {
        this.equipe1 = Objects.requireNonNull(equipe1, "A equipe 1 é obrigatória.");
        this.equipe2 = Objects.requireNonNull(equipe2, "A equipe 2 é obrigatória.");
        if (this.equipe1.getNome().equalsIgnoreCase(this.equipe2.getNome())) {
            throw new IllegalArgumentException("Os nomes das duas equipes não podem ser iguais.");
        }
        this.setAtual = 1;
        this.encerrada = false;
        this.historicoSets = new ArrayList<>();
        this.observadores = new ArrayList<>();
    }

    public void adicionarObservador(ObservadorPartida observador) {
        Objects.requireNonNull(observador, "O observador não pode ser nulo.");
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public ResultadoPonto registrarPonto(int numeroEquipe) {
        if (encerrada) {
            throw new IllegalStateException("A partida já foi encerrada. Não é possível registrar novos pontos.");
        }

        if (numeroEquipe == 1) {
            equipe1.adicionarPonto();
        } else if (numeroEquipe == 2) {
            equipe2.adicionarPonto();
        } else {
            throw new IllegalArgumentException("Equipe inválida. Informe 1 ou 2.");
        }

        return avaliarFimDeSet();
    }

    private ResultadoPonto avaliarFimDeSet() {
        int pontosEquipe1 = equipe1.getPontosSetAtual();
        int pontosEquipe2 = equipe2.getPontosSetAtual();
        int pontuacaoAlvo = (setAtual == 5) ? PONTOS_QUINTO_SET : PONTOS_SET_REGULAR;

        boolean equipe1VenceuSet = pontosEquipe1 >= pontuacaoAlvo
                && (pontosEquipe1 - pontosEquipe2) >= DIFERENCA_MINIMA;
        boolean equipe2VenceuSet = pontosEquipe2 >= pontuacaoAlvo
                && (pontosEquipe2 - pontosEquipe1) >= DIFERENCA_MINIMA;

        if (!equipe1VenceuSet && !equipe2VenceuSet) {
            return new ResultadoPonto(false, null, false);
        }

        Equipe vencedoraSet = equipe1VenceuSet ? equipe1 : equipe2;
        ResultadoSet resultadoSet = new ResultadoSet(setAtual, pontosEquipe1, pontosEquipe2, vencedoraSet.getNome());
        historicoSets.add(resultadoSet);
        vencedoraSet.adicionarSetVencido();

        equipe1.zerarPontosSet();
        equipe2.zerarPontosSet();

        if (vencedoraSet.getSetsVencidos() >= SETS_PARA_VENCER) {
            this.encerrada = true;
            this.vencedora = vencedoraSet;
        } else {
            this.setAtual++;
        }

        notificarSetFinalizado(resultadoSet);
        if (this.encerrada) {
            notificarPartidaFinalizada();
        }

        return new ResultadoPonto(true, resultadoSet, this.encerrada);
    }

    private void notificarSetFinalizado(ResultadoSet resultadoSet) {
        for (ObservadorPartida observador : observadores) {
            observador.aoFinalizarSet(this, resultadoSet);
        }
    }

    private void notificarPartidaFinalizada() {
        for (ObservadorPartida observador : observadores) {
            observador.aoFinalizarPartida(this);
        }
    }

    public Equipe getEquipe1() {
        return equipe1;
    }

    public Equipe getEquipe2() {
        return equipe2;
    }

    public int getSetAtual() {
        return setAtual;
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public Equipe getVencedora() {
        return vencedora;
    }

    public List<ResultadoSet> getHistoricoSets() {
        return Collections.unmodifiableList(historicoSets);
    }
}
