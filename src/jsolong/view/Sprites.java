package jsolong.view;

import java.util.HashMap;
import java.util.Map;

/**
 * Todos os desenhos do jogo, em pixels monocromáticos.
 * Cada sprite é uma matriz 8x8 de int: 1 = pixel aceso, 0 = pixel apagado.
 */
public final class Sprites {

    public static final int LADO = 8;

    private static final int[][] PAREDE = {
        {1, 1, 1, 1, 1, 1, 1, 1},
        {1, 0, 0, 0, 1, 0, 0, 0},
        {1, 0, 0, 0, 1, 0, 0, 0},
        {1, 1, 1, 1, 1, 1, 1, 1},
        {0, 0, 1, 0, 0, 0, 1, 0},
        {0, 0, 1, 0, 0, 0, 1, 0},
        {0, 0, 1, 0, 0, 0, 1, 0},
        {1, 1, 1, 1, 1, 1, 1, 1}
    };

    private static final int[][] VAZIO = {
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 1, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0}
    };

    private static final int[][] COLETAVEL = {
        {0, 0, 0, 1, 1, 0, 0, 0},
        {0, 0, 1, 1, 1, 1, 0, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {1, 1, 1, 1, 1, 1, 1, 1},
        {1, 1, 1, 1, 1, 1, 1, 1},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 0, 1, 1, 1, 1, 0, 0},
        {0, 0, 0, 1, 1, 0, 0, 0}
    };

    private static final int[][] JOGADOR = {
        {0, 0, 1, 1, 1, 1, 0, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 0, 1, 1, 0, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 0, 0, 1, 1, 0, 0, 0},
        {0, 0, 1, 1, 1, 1, 0, 0},
        {0, 1, 0, 1, 1, 0, 1, 0},
        {0, 0, 1, 0, 0, 1, 0, 0}
    };

    private static final int[][] SAIDA_FECHADA = {
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 0, 0, 0, 0, 1, 0},
        {0, 1, 0, 0, 0, 0, 1, 0},
        {0, 1, 0, 0, 0, 0, 1, 0},
        {0, 1, 0, 0, 0, 1, 1, 0},
        {0, 1, 0, 0, 0, 0, 1, 0},
        {0, 1, 0, 0, 0, 0, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0}
    };

    private static final int[][] SAIDA_ABERTA = {
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 1, 1, 1, 0, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0}
    };

    private static final Map<String, int[][]> TABELA = new HashMap<>();

    static {
        TABELA.put("parede", PAREDE);
        TABELA.put("vazio", VAZIO);
        TABELA.put("coletavel", COLETAVEL);
        TABELA.put("jogador", JOGADOR);
        TABELA.put("saida_fechada", SAIDA_FECHADA);
        TABELA.put("saida_aberta", SAIDA_ABERTA);
    }

    private Sprites() {
    }

    /** Devolve a matriz de pixels do sprite pelo nome. */
    public static int[][] get(String id) {
        int[][] sprite = TABELA.get(id);
        if (sprite == null) {
            throw new IllegalArgumentException("Sprite desconhecido: " + id);
        }
        return sprite;
    }
}
