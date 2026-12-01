package com.volei.messaging;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.consumer.FilterExpression;
import org.apache.rocketmq.client.apis.consumer.FilterExpressionType;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.apache.rocketmq.client.apis.message.MessageView;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class RocketMQConsumer implements AutoCloseable {

    public static final String GRUPO_CONSUMIDOR = "volei-eventos-consumer";

    private final PushConsumer pushConsumer;
    private final String idExecucao;
    private final BlockingQueue<String> filaNotificacoes;
    private final CountDownLatch confirmacaoPartidaFinalizada;
    private final Map<Integer, CountDownLatch> confirmacoesSet;

    public RocketMQConsumer(String endpoints, String idExecucao) throws ClientException {
        this.idExecucao = Objects.requireNonNull(idExecucao, "O identificador de execução é obrigatório.");
        this.filaNotificacoes = new LinkedBlockingQueue<>();
        this.confirmacaoPartidaFinalizada = new CountDownLatch(1);
        this.confirmacoesSet = new ConcurrentHashMap<>();

        ClientServiceProvider provider = ClientServiceProvider.loadService();
        ClientConfiguration configuration = ClientConfiguration.newBuilder()
                .setEndpoints(endpoints)
                .setRequestTimeout(Duration.ofSeconds(5))
                .build();

        FilterExpression filtro = new FilterExpression("*", FilterExpressionType.TAG);

        this.pushConsumer = provider.newPushConsumerBuilder()
                .setClientConfiguration(configuration)
                .setConsumerGroup(GRUPO_CONSUMIDOR)
                .setSubscriptionExpressions(Collections.singletonMap(RocketMQProducer.TOPICO, filtro))
                .setMessageListener(this::processarMensagem)
                .build();
    }

    private ConsumeResult processarMensagem(MessageView messageView) {
        try {
            String execucaoMensagem = messageView.getProperties().get(RocketMQProducer.PROP_ID_EXECUCAO);
            if (!idExecucao.equals(execucaoMensagem)) {
                return ConsumeResult.SUCCESS;
            }

            ByteBuffer buffer = messageView.getBody();
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);
            String json = new String(bytes, StandardCharsets.UTF_8);

            JsonObject payload = JsonParser.parseString(json).getAsJsonObject();
            String tipoEvento = payload.get("tipoEvento").getAsString();

            if (RocketMQProducer.TIPO_SET_FINALIZADO.equals(tipoEvento)) {
                int numeroSet = payload.get("numeroSet").getAsInt();
                int pontuacao1 = payload.get("pontuacaoEquipe1").getAsInt();
                int pontuacao2 = payload.get("pontuacaoEquipe2").getAsInt();
                String vencedora = payload.get("vencedora").getAsString();

                String notificacao = String.format(
                        "RocketMQ: Set %d finalizado! Vitória de %s (%d x %d).",
                        numeroSet, vencedora, pontuacao1, pontuacao2
                );
                filaNotificacoes.offer(notificacao);
                confirmacoesSet.computeIfAbsent(numeroSet, k -> new CountDownLatch(1)).countDown();
            } else if (RocketMQProducer.TIPO_PARTIDA_FINALIZADA.equals(tipoEvento)) {
                String equipe1 = payload.get("equipe1").getAsString();
                int sets1 = payload.get("setsEquipe1").getAsInt();
                int sets2 = payload.get("setsEquipe2").getAsInt();
                String vencedora = payload.get("vencedora").getAsString();

                int setsVencedora = vencedora.equals(equipe1) ? sets1 : sets2;
                int setsPerdedora = vencedora.equals(equipe1) ? sets2 : sets1;

                String notificacao = String.format(
                        "RocketMQ: Partida finalizada! %s venceu por %d sets a %d.",
                        vencedora, setsVencedora, setsPerdedora
                );
                filaNotificacoes.offer(notificacao);
                confirmacaoPartidaFinalizada.countDown();
            }

            return ConsumeResult.SUCCESS;
        } catch (Exception e) {
            return ConsumeResult.FAILURE;
        }
    }

    public boolean aguardarNotificacaoSet(int numeroSet, long timeoutMillis) {
        CountDownLatch latch = confirmacoesSet.computeIfAbsent(numeroSet, k -> new CountDownLatch(1));
        try {
            return latch.await(timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public boolean aguardarConfirmacaoPartidaFinalizada(long timeoutSegundos) {
        try {
            return confirmacaoPartidaFinalizada.await(timeoutSegundos, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public List<String> drenarNotificacoes() {
        List<String> mensagens = new ArrayList<>();
        filaNotificacoes.drainTo(mensagens);
        return mensagens;
    }

    @Override
    public void close() {
        try {
            pushConsumer.close();
        } catch (IOException ignored) {
        }
    }
}
