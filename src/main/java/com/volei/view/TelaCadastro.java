
package com.volei.view;

import com.volei.facade.PartidaFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class TelaCadastro extends JFrame {

    private final PartidaFacade facade;
    private final JTextField campoEquipe1;
    private final JTextField campoEquipe2;

    private final Color rosa = new Color(220, 112, 155);
    private final Color fundo = new Color(255, 247, 250);

    public TelaCadastro(PartidaFacade facade) {
        this.facade = facade;

        setTitle("Sistema de Vôlei");
        setSize(480, 430);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        JPanel painel = new JPanel();
        painel.setBackground(fundo);
        painel.setBorder(new EmptyBorder(30, 40, 30, 40));
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("🏐 Sistema de Vôlei");
        titulo.setFont(new Font("Arial", Font.BOLD, 27));
        titulo.setForeground(rosa);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Cadastre as equipes para iniciar");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitulo.setForeground(Color.DARK_GRAY);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        campoEquipe1 = criarCampo();
        campoEquipe2 = criarCampo();

        JButton botaoIniciar = new JButton("INICIAR PARTIDA");
        botaoIniciar.setFont(new Font("Arial", Font.BOLD, 15));
        botaoIniciar.setForeground(Color.WHITE);
        botaoIniciar.setBackground(rosa);
        botaoIniciar.setFocusPainted(false);
        botaoIniciar.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoIniciar.setMaximumSize(new Dimension(300, 45));
        botaoIniciar.addActionListener(e -> iniciarPartida());

        painel.add(titulo);
        painel.add(Box.createVerticalStrut(10));
        painel.add(subtitulo);
        painel.add(Box.createVerticalStrut(35));

        painel.add(criarRotulo("Nome da primeira equipe"));
        painel.add(Box.createVerticalStrut(7));
        painel.add(campoEquipe1);
        painel.add(Box.createVerticalStrut(20));

        painel.add(criarRotulo("Nome da segunda equipe"));
        painel.add(Box.createVerticalStrut(7));
        painel.add(campoEquipe2);
        painel.add(Box.createVerticalStrut(30));

        painel.add(botaoIniciar);

        add(painel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                facade.close();
                dispose();
            }
        });
    }

    private JTextField criarCampo() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Arial", Font.PLAIN, 15));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 190, 207)),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return campo;
    }

    private JLabel criarRotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(new Font("Arial", Font.BOLD, 14));
        return rotulo;
    }

    private void iniciarPartida() {
        String nome1 = campoEquipe1.getText().trim();
        String nome2 = campoEquipe2.getText().trim();

        if (nome1.isEmpty() || nome2.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Informe o nome das duas equipes.",
                    "Cadastro inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (nome1.equalsIgnoreCase(nome2)) {
            JOptionPane.showMessageDialog(
                    this,
                    "As equipes precisam ter nomes diferentes.",
                    "Cadastro inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            facade.iniciarPartida(nome1, nome2);

            TelaPartida telaPartida = new TelaPartida(facade);
            telaPartida.setVisible(true);
            dispose();

        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível iniciar a partida:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
