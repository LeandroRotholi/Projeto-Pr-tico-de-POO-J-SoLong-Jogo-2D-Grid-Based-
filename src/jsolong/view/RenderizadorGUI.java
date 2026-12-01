package jsolong.view;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JFrame;
import jsolong.model.Direcao;
import jsolong.model.JogoCore;

/**
 * Janela do jogo + captura de teclado (View/Controller).
 * Traduz as teclas em chamadas ao modelo e pede o redesenho da tela.
 */
public class RenderizadorGUI {

    private final JogoCore jogo;
    private final JFrame janela;
    private final PainelJogo painel;

    public RenderizadorGUI(JogoCore jogo) {
        this.jogo = jogo;
        this.painel = new PainelJogo(jogo);

        janela = new JFrame("J-SoLong");
        // fechar no X libera a janela; sem outras janelas, a JVM termina sozinha
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        janela.add(painel);
        janela.pack();
        janela.setResizable(false);
        janela.setLocationRelativeTo(null);

        painel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                tratarTecla(e.getKeyCode());
            }
        });
    }

    public void exibir() {
        janela.setVisible(true);
        painel.requestFocusInWindow();
    }

    private void tratarTecla(int tecla) {
        Direcao direcao = null;

        switch (tecla) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> direcao = Direcao.CIMA;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> direcao = Direcao.BAIXO;
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> direcao = Direcao.ESQUERDA;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> direcao = Direcao.DIREITA;
            case KeyEvent.VK_ESCAPE -> {
                janela.dispose(); // fecha a janela e libera os recursos nativos
                return;
            }
            default -> { }
        }

        if (direcao != null && jogo.mover(direcao)) {
            System.out.println("Movimentos: " + jogo.getMovimentos());
            if (jogo.isVitoria()) {
                System.out.println("Você venceu em " + jogo.getMovimentos() + " movimentos!");
            }
            painel.repaint();
        }
    }
}
