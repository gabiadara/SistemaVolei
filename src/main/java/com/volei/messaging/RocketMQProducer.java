package com.volei.messaging;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.volei.model.Partida;
import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.producer.Producer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

public class RocketMQProducer implements AutoCloseable {

    public static final String TOPICO = "volei-eventos";
    public static final String ENDPOINT_PADRAO = "127.0.0.1:8081";
    public static final String PROP_ID_EXECUCAO = "idExecucao";
    public static final String TIPO_SET_FINALIZADO = "SET_FINALIZADO";
    public static final String TIPO_PARTIDA_FINALIZADA = "PARTIDA_FINALIZADA";

    private final ClientServiceProvider provider;
    private final Producer producer;
    private final Gson gson;
    private final String idExecucao;

    public RocketMQProducer(String endpoints, String idExecucao) throws ClientException {
        this.idExecucao = Objects.requireNonNull(idExecucao, "O identificador de execução é obrigatório.");
        this.gson = new GsonBuilder().create();
        this.provider = ClientServiceProvider.loadService();

        ClientConfiguration configuration = ClientConfiguration.newBuilder()
                .setEndpoints(endpoints)
                .setRequestTimeout(Duration.ofSeconds(5))
                .build();

        this.producer = provider.newProducerBuilder()
                .setClientConfiguration(configuration)
                .setTopics(TOPICO)
                .build();
    }

    public void publicarSetFinalizado(Partida partida, Partida.ResultadoSet resultadoSet) {
        JsonObject json = new JsonObject();
        json.addProperty("tipoEvento", TIPO_SET_FINALIZADO);
        json.addProperty("numeroSet", resultadoSet.numeroSet());
        json.addProperty("equipe1", partida.getEquipe1().getNome());
        json.addProperty("pontuacaoEquipe1", resultadoSet.pontosEquipe1());
        json.addProperty("equipe2", partida.getEquipe2().getNome());
        json.addProperty("pontuacaoEquipe2", resultadoSet.pontosEquipe2());
        json.addProperty("vencedora", resultadoSet.vencedora());

        String chave = "set-" + resultadoSet.numeroSet() + "-" + idExecucao;
        enviarMensagem(TIPO_SET_FINALIZADO, chave, gson.toJson(json));
    }

    public void publicarPartidaFinalizada(Partida partida) {
        JsonObject json = new JsonObject();
        json.addProperty("tipoEvento", TIPO_PARTIDA_FINALIZADA);
        json.addProperty("equipe1", partida.getEquipe1().getNome());
        json.addProperty("setsEquipe1", partida.getEquipe1().getSetsVencidos());
        json.addProperty("equipe2", partida.getEquipe2().getNome());
        json.addProperty("setsEquipe2", partida.getEquipe2().getSetsVencidos());
        json.addProperty("vencedora", partida.getVencedora().getNome());

        String chave = "partida-" + idExecucao;
        enviarMensagem(TIPO_PARTIDA_FINALIZADA, chave, gson.toJson(json));
    }

    private void enviarMensagem(String tag, String chave, String corpoJson) {
        Message message = provider.newMessageBuilder()
                .setTopic(TOPICO)
                .setTag(tag)
                .setKeys(chave)
                .addProperty(PROP_ID_EXECUCAO, idExecucao)
                .setBody(corpoJson.getBytes(StandardCharsets.UTF_8))
                .build();

        try {
            producer.send(message);
        } catch (ClientException e) {
            throw new IllegalStateException("Falha ao publicar evento '" + tag + "' no RocketMQ: " + e.getMessage(), e);
        }
    }

    @Override
    public void close() {
        try {
            producer.close();
        } catch (IOException ignored) {
            // Encerramento seguro do recurso.
        }
    }
}
