package com.volei;

import com.volei.builder.PartidaBuilder;
import com.volei.model.Partida;
import com.volei.observer.ObservadorPartida;
import com.volei.singleton.GerenciadorPartida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    private Partida partida;
    private List<Partida.ResultadoSet> setsNotificados;
    private List<Partida> partidasNotificadas;

    @BeforeEach
    void setUp() {
        setsNotificados = new ArrayList<>();
        partidasNotificadas = new ArrayList<>();

        ObservadorPartida observadorTeste = new ObservadorPartida() {
            @Override
            public void aoFinalizarSet(Partida partida, Partida.ResultadoSet resultadoSet) {
                setsNotificados.add(resultadoSet);
            }

            @Override
            public void aoFinalizarPartida(Partida partida) {
                partidasNotificadas.add(partida);
            }
        };

        partida = new PartidaBuilder()
                .comEquipe1("Equipe Azul")
                .comEquipe2("Equipe Vermelha")
                .comObservador(observadorTeste)
                .build();
    }

    @Test
    @DisplayName("1. Deve vencer o set ao atingir 25 pontos com diferença mínima de dois")
    void deveVencerSetCom25PontosEDiferencaMinimaDeDois() {
        marcarPontos(1, 24);
        marcarPontos(2, 20);

        Partida.ResultadoPonto resultado = partida.registrarPonto(1);

        assertTrue(resultado.setFinalizado());
        assertFalse(resultado.partidaEncerrada());
        assertNotNull(resultado.resultadoSet());
        assertEquals(1, resultado.resultadoSet().numeroSet());
        assertEquals(25, resultado.resultadoSet().pontosEquipe1());
        assertEquals(20, resultado.resultadoSet().pontosEquipe2());
        assertEquals("Equipe Azul", resultado.resultadoSet().vencedora());
        assertEquals(1, partida.getEquipe1().getSetsVencidos());
        assertEquals(0, partida.getEquipe2().getSetsVencidos());
        assertEquals(0, partida.getEquipe1().getPontosSetAtual());
        assertEquals(0, partida.getEquipe2().getPontosSetAtual());
        assertEquals(2, partida.getSetAtual());
        assertEquals(1, setsNotificados.size());
    }

    @Test
    @DisplayName("2. Deve continuar o set quando o placar estiver empatado em 24 x 24")
    void deveContinuarSetEm24a24() {
        marcarPontos(1, 24);
        marcarPontos(2, 24);

        assertEquals(1, partida.getSetAtual());
        assertEquals(24, partida.getEquipe1().getPontosSetAtual());
        assertEquals(24, partida.getEquipe2().getPontosSetAtual());
        assertEquals(0, partida.getEquipe1().getSetsVencidos());
        assertEquals(0, partida.getEquipe2().getSetsVencidos());
        assertTrue(setsNotificados.isEmpty());
    }

    @Test
    @DisplayName("3. Deve continuar o set quando o placar estiver em 25 x 24")
    void deveContinuarSetEm25a24() {
        marcarPontos(1, 24);
        marcarPontos(2, 24);

        Partida.ResultadoPonto resultado = partida.registrarPonto(1);

        assertFalse(resultado.setFinalizado());
        assertEquals(1, partida.getSetAtual());
        assertEquals(25, partida.getEquipe1().getPontosSetAtual());
        assertEquals(24, partida.getEquipe2().getPontosSetAtual());
        assertTrue(setsNotificados.isEmpty());
    }

    @Test
    @DisplayName("4. Deve vencer o set quando o placar chegar a 26 x 24")
    void deveVencerSetEm26a24() {
        marcarPontos(1, 24);
        marcarPontos(2, 24);
        partida.registrarPonto(1); // 25 x 24

        Partida.ResultadoPonto resultado = partida.registrarPonto(1); // 26 x 24

        assertTrue(resultado.setFinalizado());
        assertEquals(26, resultado.resultadoSet().pontosEquipe1());
        assertEquals(24, resultado.resultadoSet().pontosEquipe2());
        assertEquals("Equipe Azul", resultado.resultadoSet().vencedora());
        assertEquals(1, partida.getEquipe1().getSetsVencidos());
        assertEquals(2, partida.getSetAtual());
    }

    @Test
    @DisplayName("5. Deve vencer o quinto set ao atingir 15 pontos com diferença mínima de dois")
    void deveVencerQuintoSetCom15PontosEDiferencaDeDois() {
        vencerSetRegular(1); // 1 x 0
        vencerSetRegular(2); // 1 x 1
        vencerSetRegular(1); // 2 x 1
        vencerSetRegular(2); // 2 x 2

        assertEquals(5, partida.getSetAtual());
        assertFalse(partida.isEncerrada());

        marcarPontos(1, 14);
        marcarPontos(2, 13);
        Partida.ResultadoPonto resultado = partida.registrarPonto(1); // 15 x 13

        assertTrue(resultado.setFinalizado());
        assertTrue(resultado.partidaEncerrada());
        assertEquals(5, resultado.resultadoSet().numeroSet());
        assertEquals(15, resultado.resultadoSet().pontosEquipe1());
        assertEquals(13, resultado.resultadoSet().pontosEquipe2());
        assertEquals("Equipe Azul", partida.getVencedora().getNome());
        assertEquals(1, partidasNotificadas.size());
    }

    @Test
    @DisplayName("6. Deve continuar o quinto set quando não houver diferença de dois pontos")
    void deveContinuarQuintoSetSemDiferencaDeDoisPontos() {
        vencerSetRegular(1);
        vencerSetRegular(2);
        vencerSetRegular(1);
        vencerSetRegular(2);

        assertEquals(5, partida.getSetAtual());

        marcarPontos(1, 14);
        marcarPontos(2, 14);
        Partida.ResultadoPonto em15a14 = partida.registrarPonto(1); // 15 x 14

        assertFalse(em15a14.setFinalizado());
        assertFalse(partida.isEncerrada());
        assertEquals(5, partida.getSetAtual());
        assertEquals(15, partida.getEquipe1().getPontosSetAtual());
        assertEquals(14, partida.getEquipe2().getPontosSetAtual());

        Partida.ResultadoPonto em16a14 = partida.registrarPonto(1); // 16 x 14
        assertTrue(em16a14.setFinalizado());
        assertTrue(em16a14.partidaEncerrada());
        assertEquals(16, em16a14.resultadoSet().pontosEquipe1());
        assertEquals(14, em16a14.resultadoSet().pontosEquipe2());
    }

    @Test
    @DisplayName("7. Deve encerrar automaticamente a partida quando uma equipe conquistar três sets")
    void deveEncerrarPartidaAutomaticamenteAoConquistarTresSets() {
        vencerSetRegular(1);
        vencerSetRegular(2);
        vencerSetRegular(1);
        vencerSetRegular(1); // Equipe Azul fecha 3 x 1

        assertTrue(partida.isEncerrada());
        assertEquals(3, partida.getEquipe1().getSetsVencidos());
        assertEquals(1, partida.getEquipe2().getSetsVencidos());
        assertEquals("Equipe Azul", partida.getVencedora().getNome());
        assertEquals(4, setsNotificados.size());
        assertEquals(1, partidasNotificadas.size());

        assertThrows(IllegalStateException.class, () -> partida.registrarPonto(1));
    }

    @Test
    @DisplayName("Deve validar regras de criação no PartidaBuilder e Singleton no GerenciadorPartida")
    void deveValidarBuilderESingleton() {
        assertThrows(IllegalArgumentException.class, () ->
                new PartidaBuilder().comEquipe1("   ").comEquipe2("Time B").build());

        assertThrows(IllegalArgumentException.class, () ->
                new PartidaBuilder().comEquipe1("Equipe Azul").comEquipe2("equipe azul").build());

        GerenciadorPartida instancia1 = GerenciadorPartida.getInstancia();
        GerenciadorPartida instancia2 = GerenciadorPartida.getInstancia();
        assertSame(instancia1, instancia2);

        instancia1.iniciarNovaPartida(partida);
        assertSame(partida, instancia2.getPartidaAtual());
        instancia1.limparPartida();
    }

    private void marcarPontos(int numeroEquipe, int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            partida.registrarPonto(numeroEquipe);
        }
    }

    private void vencerSetRegular(int numeroEquipe) {
        marcarPontos(numeroEquipe, 25);
    }
}
