package com.volei.observer;

import com.volei.messaging.RocketMQProducer;
import com.volei.model.Partida;

import java.util.Objects;

public class NotificadorPartida implements ObservadorPartida {

    private final RocketMQProducer producer;

    public NotificadorPartida(RocketMQProducer producer) {
        this.producer = Objects.requireNonNull(producer, "O produtor RocketMQ é obrigatório.");
    }

    @Override
    public void aoFinalizarSet(Partida partida, Partida.ResultadoSet resultadoSet) {
        producer.publicarSetFinalizado(partida, resultadoSet);
    }

    @Override
    public void aoFinalizarPartida(Partida partida) {
        producer.publicarPartidaFinalizada(partida);
    }
}
