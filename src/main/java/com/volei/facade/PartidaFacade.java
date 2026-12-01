package com.volei.facade;

import com.volei.builder.PartidaBuilder;
import com.volei.messaging.RocketMQConsumer;
import com.volei.messaging.RocketMQProducer;
import com.volei.model.Partida;
import com.volei.observer.NotificadorPartida;
import com.volei.singleton.GerenciadorPartida;
import org.apache.rocketmq.client.apis.ClientException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.UUID;

public class PartidaFacade implements AutoCloseable {

    private static final int TIMEOUT_CONEXAO_MS = 2500;

    private final String endpoint;
    private final GerenciadorPartida gerenciadorPartida;
    private RocketMQProducer producer;
    private RocketMQConsumer consumer;

    public PartidaFacade() {
        this(RocketMQProducer.ENDPOINT_PADRAO);
    }

    public PartidaFacade(String endpoint) {
        this.endpoint = endpoint;
        this.gerenciadorPartida = GerenciadorPartida.getInstancia();
    }

    public void inicializarMensageria() {
        verificarPortaProxyDisponivel();

        String idExecucao = UUID.randomUUID().toString();
        RocketMQConsumer novoConsumer = null;
        RocketMQProducer novoProducer = null;

        try {
            novoConsumer = new RocketMQConsumer(endpoint, idExecucao);
            novoProducer = new RocketMQProducer(endpoint, idExecucao);
            this.consumer = novoConsumer;
            this.producer = novoProducer;
        } catch (ClientException | RuntimeException e) {
            fecharSilenciosamente(novoProducer);
            fecharSilenciosamente(novoConsumer);
            throw new IllegalStateException(
                    "Não foi possível conectar ao Apache RocketMQ em " + endpoint
                            + " (ou o tópico '" + RocketMQProducer.TOPICO + "' ainda não está disponível). "
                            + "Verifique se os serviços do RocketMQ (NameServer, Broker e Proxy) foram iniciados "
                            + "com 'docker compose up -d'. Detalhe: " + e.getMessage(),
                    e
            );
        }
    }

    private void verificarPortaProxyDisponivel() {
        String[] partes = endpoint.split(":");
        if (partes.length != 2) {
            throw new IllegalArgumentException("Endpoint do RocketMQ inválido: " + endpoint);
        }
        String host = partes[0];
        int porta = Integer.parseInt(partes[1]);

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, porta), TIMEOUT_CONEXAO_MS);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Apache RocketMQ indisponível em " + endpoint
                            + ". É necessário iniciar os serviços do RocketMQ (docker compose up -d) antes de iniciar a partida.",
                    e
            );
        }
    }

    public Partida iniciarPartida(String nomeEquipe1, String nomeEquipe2) {
        if (producer == null || consumer == null) {
            throw new IllegalStateException("A conexão com o RocketMQ precisa ser inicializada antes da partida.");
        }

        Partida partida = new PartidaBuilder()
                .comEquipe1(nomeEquipe1)
                .comEquipe2(nomeEquipe2)
                .comObservador(new NotificadorPartida(producer))
                .build();

        gerenciadorPartida.iniciarNovaPartida(partida);
        return partida;
    }

    public Partida.ResultadoPonto registrarPonto(int numeroEquipe) {
        return gerenciadorPartida.getPartidaAtual().registrarPonto(numeroEquipe);
    }

    public Partida getPartidaAtual() {
        return gerenciadorPartida.getPartidaAtual();
    }

    public boolean isPartidaEncerrada() {
        return gerenciadorPartida.possuiPartida() && gerenciadorPartida.getPartidaAtual().isEncerrada();
    }

    public boolean aguardarNotificacaoSet(int numeroSet, long timeoutMillis) {
        if (consumer == null) {
            return false;
        }
        return consumer.aguardarNotificacaoSet(numeroSet, timeoutMillis);
    }

    public List<String> consumirNotificacoesPendentes() {
        if (consumer == null) {
            return List.of();
        }
        return consumer.drenarNotificacoes();
    }

    public boolean aguardarConfirmacaoFinalizacao(long timeoutSegundos) {
        if (consumer == null) {
            return false;
        }
        return consumer.aguardarConfirmacaoPartidaFinalizada(timeoutSegundos);
    }

    @Override
    public void close() {
        fecharSilenciosamente(producer);
        fecharSilenciosamente(consumer);
        producer = null;
        consumer = null;
        gerenciadorPartida.limparPartida();
    }

    private void fecharSilenciosamente(AutoCloseable recurso) {
        if (recurso != null) {
            try {
                recurso.close();
            } catch (Exception ignored) {
            }
        }
    }
}
