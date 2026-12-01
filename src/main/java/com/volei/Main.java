
package com.volei;

import com.volei.facade.PartidaFacade;
import com.volei.messaging.RocketMQProducer;
import com.volei.view.TelaCadastro;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

public class Main {

    public static void main(String[] args) {
        String endpoint = (args != null && args.length > 0 && !args[0].isBlank())
                ? args[0].trim()
                : RocketMQProducer.ENDPOINT_PADRAO;

        SwingUtilities.invokeLater(() -> {
            PartidaFacade facade = new PartidaFacade(endpoint);

            try {
                facade.inicializarMensageria();

                TelaCadastro tela = new TelaCadastro(facade);
                tela.setVisible(true);

            } catch (RuntimeException e) {
                facade.close();

                JOptionPane.showMessageDialog(
                        null,
                        "Não foi possível conectar ao Apache RocketMQ:\n\n"
                                + e.getMessage(),
                        "Erro de conexão",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
