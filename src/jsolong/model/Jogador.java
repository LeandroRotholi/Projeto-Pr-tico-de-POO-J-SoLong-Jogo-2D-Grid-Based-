package jsolong.model;

/** O personagem controlado pelo teclado (caractere P no arquivo .ber). */
public class Jogador extends ElementoMapa {

    public Jogador(int x, int y) {
        super(x, y);
    }

    @Override
    public String getIdSprite() {
        return "jogador";
    }

    @Override
    public char getSimbolo() {
        return 'P';
    }
}
