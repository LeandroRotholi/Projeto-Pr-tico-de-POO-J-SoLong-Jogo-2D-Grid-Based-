package jsolong.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import jsolong.model.JogoCore;
import jsolong.model.Jogador;
import jsolong.model.Mapa;

/**
 * Painel que desenha o estado do jogo usando Graphics2D.
 * Só lê o modelo; nunca altera nada nele.
 */
public class PainelJogo extends JPanel {

    private static final int PIXEL = 4;                    // tamanho de cada "pixel" na tela
    private static final int TILE = Sprites.LADO * PIXEL;  // tamanho de uma célula (32 px)
    private static final int ALTURA_PLACAR = 32;

    private static final Color COR_FUNDO = new Color(10, 16, 10);
    private static final Color COR_PIXEL = new Color(51, 255, 102);

    private final JogoCore jogo;

    public PainelJogo(JogoCore jogo) {
        this.jogo = jogo;
        Mapa mapa = jogo.getMapa();
        setPreferredSize(new Dimension(mapa.getLargura() * TILE,
                mapa.getAltura() * TILE + ALTURA_PLACAR));
        setBackground(COR_FUNDO);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // pinta o fundo
        Graphics2D g2 = (Graphics2D) g;
        Mapa mapa = jogo.getMapa();

        // 1) células do mapa
        for (int y = 0; y < mapa.getAltura(); y++) {
            for (int x = 0; x < mapa.getLargura(); x++) {
                String id = mapa.getElemento(x, y).getIdSprite();
                desenharSprite(g2, Sprites.get(id), x * TILE, y * TILE);
            }
        }

        // 2) jogador por cima (limpa a célula antes para não misturar com a saída)
        Jogador jogador = mapa.getJogador();
        g2.setColor(COR_FUNDO);
        g2.fillRect(jogador.getX() * TILE, jogador.getY() * TILE, TILE, TILE);
        desenharSprite(g2, Sprites.get(jogador.getIdSprite()), jogador.getX() * TILE, jogador.getY() * TILE);

        // 3) placar
        desenharPlacar(g2, mapa);

        // 4) mensagem de vitória
        if (jogo.isVitoria()) {
            desenharVitoria(g2, mapa);
        }
    }

    /** Percorre a matriz int[][] e pinta um quadrado para cada pixel igual a 1. */
    private void desenharSprite(Graphics2D g2, int[][] sprite, int origemX, int origemY) {
        g2.setColor(COR_PIXEL);
        for (int linha = 0; linha < sprite.length; linha++) {
            for (int coluna = 0; coluna < sprite[linha].length; coluna++) {
                if (sprite[linha][coluna] == 1) {
                    g2.fillRect(origemX + coluna * PIXEL, origemY + linha * PIXEL, PIXEL, PIXEL);
                }
            }
        }
    }

    private void desenharPlacar(Graphics2D g2, Mapa mapa) {
        int yPlacar = mapa.getAltura() * TILE;
        g2.setColor(COR_PIXEL);
        g2.drawLine(0, yPlacar, getWidth(), yPlacar);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        String texto = "PASSOS: " + jogo.getMovimentos()
                + "   ITENS: " + jogo.getColetaveisPegos() + "/" + mapa.getTotalColetaveis();
        g2.drawString(texto, 8, yPlacar + 21);
    }

    private void desenharVitoria(Graphics2D g2, Mapa mapa) {
        String linha1 = "VOCE VENCEU!";
        String linha2 = "ESC PARA SAIR";
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();

        int largura = Math.max(fm.stringWidth(linha1), fm.stringWidth(linha2)) + 32;
        int altura = 64;
        int x = (mapa.getLargura() * TILE - largura) / 2;
        int y = (mapa.getAltura() * TILE - altura) / 2;

        g2.setColor(COR_FUNDO);
        g2.fillRect(x, y, largura, altura);
        g2.setColor(COR_PIXEL);
        g2.drawRect(x, y, largura, altura);
        g2.drawString(linha1, x + (largura - fm.stringWidth(linha1)) / 2, y + 26);
        g2.drawString(linha2, x + (largura - fm.stringWidth(linha2)) / 2, y + 48);
    }
}
