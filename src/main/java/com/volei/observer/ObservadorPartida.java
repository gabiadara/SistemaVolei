package com.volei.observer;

import com.volei.model.Partida;

public interface ObservadorPartida {

    void aoFinalizarSet(Partida partida, Partida.ResultadoSet resultadoSet);

    void aoFinalizarPartida(Partida partida);
}
