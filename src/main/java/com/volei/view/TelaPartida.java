
package com.volei.view;

import com.volei.facade.PartidaFacade;
import com.volei.model.Equipe;
import com.volei.model.Partida;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class TelaPartida extends JFrame {

    private final PartidaFacade facade;

    private final JLabel labelSetAtual;
    private final JLabel labelPontos1;
    private final JLabel labelPontos2;
    private final JLabel labelSets1;
    private final JLabel labelSets2;
    private final JLabel labelNome1;
    private final JLabel labelNome2;

    private final JTextArea historico;
    private final JTextArea notificacoes;

    private final JButton botaoPonto1;
    private final JButton botaoPonto2;

    private final Timer timer;
    private boolean finalizacaoEmAndamento = false;
    private boolean resultadoExibido = false;

    private final Color rosa = new Color(220, 112, 155);
    private final Color fundo = new Color(255, 247, 250);

    public TelaPartida(PartidaFacade facade) {
        this.facade = facade;

        setTitle("Placar - Sistema de Vôlei");
        setSize(850, 720);
        setMinimumSize(new Dimension(700, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        Partida partida = facade.getPartidaAtual();

        labelNome1 = new JLabel(partida.getEquipe1().getNome());
        labelNome2 = new JLabel(partida.getEquipe2().getNome());

        labelPontos1 = criarPlacar();
        labelPontos2 = criarPlacar();

        labelSets1 = criarLabelSets();
        labelSets2 = criarLabelSets();

        labelSetAtual = new JLabel();
        labelSetAtual.setFont(new Font("Arial", Font.BOLD, 22));
        labelSetAtual.setForeground(rosa);
        labelSetAtual.setHorizontalAlignment(SwingConstants.CENTER);

        botaoPonto1 = criarBotaoPonto();
        botaoPonto2 = criarBotaoPonto();

        historico = criarAreaTexto();
        notificacoes = criarAreaTexto();

        montarInterface();
        atualizarPlacar();

        timer = new Timer(300, e -> atualizarInterface());
        timer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                timer.stop();
                facade.close();
                dispose();
            }
        });
    }

    private void montarInterface() {
        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(fundo);
        principal.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("🏐 PLACAR DA PARTIDA");
        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(rosa);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(titulo, BorderLayout.NORTH);

        labelSetAtual.setBorder(new EmptyBorder(15, 0, 5, 0));
        topo.add(labelSetAtual, BorderLayout.CENTER);

        principal.add(topo, BorderLayout.NORTH);

        JPanel equipes = new JPanel(new GridLayout(1, 2, 20, 0));
        equipes.setOpaque(false);

        equipes.add(criarPainelEquipe(
                labelNome1, labelPontos1, labelSets1, botaoPonto1
        ));

        equipes.add(criarPainelEquipe(
                labelNome2, labelPontos2, labelSets2, botaoPonto2
        ));

        botaoPonto1.addActionListener(e -> registrarPonto(1));
        botaoPonto2.addActionListener(e -> registrarPonto(2));

        JPanel centro = new JPanel(new BorderLayout(10, 15));
        centro.setOpaque(false);
        centro.add(equipes, BorderLayout.CENTER);

        JPanel inferior = new JPanel(new GridLayout(1, 2, 15, 0));
        inferior.setOpaque(false);

        inferior.add(criarPainelTexto("HISTÓRICO DOS SETS", historico));
        inferior.add(criarPainelTexto("NOTIFICAÇÕES ROCKETMQ", notificacoes));

        centro.add(inferior, BorderLayout.SOUTH);

        principal.add(centro, BorderLayout.CENTER);

        add(principal);
    }

    private JPanel criarPainelEquipe(
            JLabel nome,
            JLabel pontos,
            JLabel sets,
            JButton botao
    ) {
        JPanel painel = new JPanel();
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 190, 207), 2),
                new EmptyBorder(25, 15, 25, 15)
        ));
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        nome.setFont(new Font("Arial", Font.BOLD, 19));
        nome.setForeground(new Color(100, 65, 85));
        nome.setAlignmentX(Component.CENTER_ALIGNMENT);

        pontos.setAlignmentX(Component.CENTER_ALIGNMENT);
        sets.setAlignmentX(Component.CENTER_ALIGNMENT);
        botao.setAlignmentX(Component.CENTER_ALIGNMENT);

        painel.add(Box.createVerticalStrut(15));
        painel.add(nome);
        painel.add(Box.createVerticalStrut(25));
        painel.add(pontos);
        painel.add(Box.createVerticalStrut(10));
        painel.add(sets);
        painel.add(Box.createVerticalStrut(30));
        painel.add(botao);
        painel.add(Box.createVerticalStrut(15));

        return painel;
    }

    private JLabel criarPlacar() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Arial", Font.BOLD, 65));
        label.setForeground(rosa);
        return label;
    }

    private JLabel criarLabelSets() {
        JLabel label = new JLabel("0 sets");
        label.setFont(new Font("Arial", Font.PLAIN, 17));
        label.setForeground(Color.DARK_GRAY);
        return label;
    }

    private JButton criarBotaoPonto() {
        JButton botao = new JButton("+");
        botao.setFont(new Font("Arial", Font.BOLD, 30));
        botao.setForeground(Color.WHITE);
        botao.setBackground(rosa);
        botao.setFocusPainted(false);
        botao.setPreferredSize(new Dimension(110, 55));
        return botao;
    }

    private JTextArea criarAreaTexto() {
        JTextArea area = new JTextArea(7, 25);
        area.setEditable(false);
        area.setFont(new Font("Arial", Font.PLAIN, 12));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(255, 250, 252));
        return area;
    }

    private JPanel criarPainelTexto(String titulo, JTextArea area) {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setOpaque(false);

        JLabel label = new JLabel(titulo);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(rosa);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(235, 190, 207)));

        painel.add(label, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);

        return painel;
    }

    private void registrarPonto(int numeroEquipe) {
        if (facade.isPartidaEncerrada() || finalizacaoEmAndamento) {
            return;
        }

        try {
            Partida.ResultadoPonto resultado = facade.registrarPonto(numeroEquipe);

            atualizarPlacar();

            if (resultado.setFinalizado()) {
                atualizarHistorico();

                Partida.ResultadoSet set = resultado.resultadoSet();

                JOptionPane.showMessageDialog(
                        this,
                        "Set " + set.numeroSet() + " finalizado!\n"
                                + set.pontosEquipe1() + " x " + set.pontosEquipe2()
                                + "\nVencedora: " + set.vencedora(),
                        "Set finalizado",
                        JOptionPane.INFORMATION_MESSAGE
                );

                if (resultado.partidaEncerrada()) {
                    iniciarConfirmacaoFinal();
                }
            }

        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erro ao registrar ponto",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void atualizarInterface() {
        atualizarPlacar();
        atualizarHistorico();

        List<String> mensagens = facade.consumirNotificacoesPendentes();

        for (String mensagem : mensagens) {
            notificacoes.append(mensagem + "\n\n");
            notificacoes.setCaretPosition(notificacoes.getDocument().getLength());
        }

        if (facade.isPartidaEncerrada() && !finalizacaoEmAndamento && !resultadoExibido) {
            iniciarConfirmacaoFinal();
        }
    }

    private void atualizarPlacar() {
        Partida partida = facade.getPartidaAtual();

        Equipe equipe1 = partida.getEquipe1();
        Equipe equipe2 = partida.getEquipe2();

        labelPontos1.setText(String.valueOf(equipe1.getPontosSetAtual()));
        labelPontos2.setText(String.valueOf(equipe2.getPontosSetAtual()));

        labelSets1.setText(equipe1.getSetsVencidos() + " sets");
        labelSets2.setText(equipe2.getSetsVencidos() + " sets");

        labelSetAtual.setText(
                partida.isEncerrada()
                        ? "PARTIDA FINALIZADA"
                        : "SET " + partida.getSetAtual()
        );

        boolean partidaAtiva = !partida.isEncerrada() && !finalizacaoEmAndamento;

        botaoPonto1.setEnabled(partidaAtiva);
        botaoPonto2.setEnabled(partidaAtiva);
    }

    private void atualizarHistorico() {
        Partida partida = facade.getPartidaAtual();

        StringBuilder texto = new StringBuilder();

        for (Partida.ResultadoSet set : partida.getHistoricoSets()) {
            texto.append("Set ")
                    .append(set.numeroSet())
                    .append(": ")
                    .append(set.pontosEquipe1())
                    .append(" x ")
                    .append(set.pontosEquipe2())
                    .append(" - ")
                    .append(set.vencedora())
                    .append("\n");
        }

        historico.setText(texto.toString());
    }

    private void iniciarConfirmacaoFinal() {
        if (finalizacaoEmAndamento || resultadoExibido) {
            return;
        }

        finalizacaoEmAndamento = true;
        atualizarPlacar();

        notificacoes.append("Aguardando confirmação da partida pelo RocketMQ...\n\n");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return facade.aguardarConfirmacaoFinalizacao(10);
            }

            @Override
            protected void done() {
                try {
                    boolean confirmado = get();
                    exibirResultadoFinal(confirmado);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            TelaPartida.this,
                            "Não foi possível confirmar o evento no RocketMQ.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    exibirResultadoFinal(false);
                }
            }
        };

        worker.execute();
    }

    private void exibirResultadoFinal(boolean confirmado) {
        if (resultadoExibido) {
            return;
        }

        resultadoExibido = true;
        timer.stop();

        Partida partida = facade.getPartidaAtual();

        atualizarPlacar();
        atualizarHistorico();

        List<String> mensagens = facade.consumirNotificacoesPendentes();
        for (String mensagem : mensagens) {
            notificacoes.append(mensagem + "\n\n");
        }

        String resultado = "RESULTADO FINAL\n\n"
                + partida.getEquipe1().getNome() + " x "
                + partida.getEquipe2().getNome() + "\n\n";

        for (Partida.ResultadoSet set : partida.getHistoricoSets()) {
            resultado += "Set " + set.numeroSet() + ": "
                    + set.pontosEquipe1() + " x "
                    + set.pontosEquipe2() + "\n";
        }

        resultado += "\nResultado: "
                + partida.getEquipe1().getSetsVencidos() + " x "
                + partida.getEquipe2().getSetsVencidos()
                + "\n\nVENCEDORA: " + partida.getVencedora().getNome();

        resultado += confirmado
                ? "\n\nEvento confirmado pelo RocketMQ!"
                : "\n\nAtenção: não houve confirmação do Consumer dentro do prazo.";

        JOptionPane.showMessageDialog(
                this,
                resultado,
                "Partida encerrada",
                JOptionPane.INFORMATION_MESSAGE
        );

        notificacoes.append(confirmado
                ? "Evento PARTIDA_FINALIZADA confirmado pelo Consumer.\n"
                : "Tempo limite de confirmação esgotado.\n");
    }
}
