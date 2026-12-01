package jsolong;

import java.awt.GraphicsEnvironment;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import jsolong.model.JogoCore;
import jsolong.model.LeitorMapa;
import jsolong.model.Mapa;
import jsolong.model.MapaInvalidoException;
import jsolong.view.RenderizadorGUI;


/** Ponto de entrada. Uso: java jsolong.Main [caminho/do/mapa.ber] */
public class Main {

public static void main(String[] args) {
    String[] mapasDisponiveis = {
        "mapas/validos/mapa1.ber",
        "mapas/validos/mapa2.ber",
        "mapas/validos/mapa3.ber"
    };

    String caminho;
    if (args.length > 0) {
        caminho = args[0];
    } else {
        int indiceSorteado = ThreadLocalRandom.current().nextInt(mapasDisponiveis.length);
        caminho = mapasDisponiveis[indiceSorteado];
    }

    System.out.println("Carregando mapa: " + caminho);

    Mapa mapa;
    try {
        mapa = LeitorMapa.carregar(caminho);
    } catch (MapaInvalidoException e) {
        System.err.println("Erro no mapa: " + e.getMessage());
        if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mapa inválido", JOptionPane.ERROR_MESSAGE);
        }
        System.exit(1);
        return;
    }
    JogoCore jogo = new JogoCore(mapa);
        SwingUtilities.invokeLater(() -> new RenderizadorGUI(jogo).exibir());
}
}
