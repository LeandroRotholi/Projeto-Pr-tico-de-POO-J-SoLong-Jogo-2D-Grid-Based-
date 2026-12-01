package jsolong.model;

/**
 * Classe base abstrata de tudo que existe em uma célula do mapa.
 * Guarda a posição (x, y), um identificador de sprite (usado pela View
 * para escolher a matriz de pixels) e o comportamento base de colisão.
 */
public abstract class ElementoMapa {

    private int x;
    private int y;

    protected ElementoMapa(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /** Só o pacote model pode mudar a posição (encapsulamento). */
    void setPosicao(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /** Nome do sprite (ex.: "parede"). A View traduz o nome em int[][]. */
    public abstract String getIdSprite();

    /** Caractere que representa o elemento no arquivo .ber. */
    public abstract char getSimbolo();

    /** Colisão: por padrão o elemento deixa o jogador passar. */
    public boolean bloqueiaPassagem() {
        return false;
    }

    /** Chamado quando o jogador entra na célula. Por padrão não faz nada. */
    public void aoEntrar(JogoCore jogo) {
    }
}
