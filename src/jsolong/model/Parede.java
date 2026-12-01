package jsolong.model;

/** Parede (caractere 1): bloqueia o movimento do jogador. */
public class Parede extends ElementoMapa {

    public Parede(int x, int y) {
        super(x, y);
    }

    @Override
    public String getIdSprite() {
        return "parede";
    }

    @Override
    public char getSimbolo() {
        return '1';
    }

    @Override
    public boolean bloqueiaPassagem() {
        return true;
    }
}
