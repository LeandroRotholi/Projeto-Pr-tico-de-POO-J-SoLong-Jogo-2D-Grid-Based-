package jsolong.model;

/** Espaço vazio (caractere 0): o jogador pode andar livremente. */
public class Vazio extends ElementoMapa {

    public Vazio(int x, int y) {
        super(x, y);
    }

    @Override
    public String getIdSprite() {
        return "vazio";
    }

    @Override
    public char getSimbolo() {
        return '0';
    }
}
