package jsolong.model;

/** Item colecionável (caractere C). Some do mapa quando o jogador o pega. */
public class Coletavel extends ElementoMapa {

    private boolean coletado = false;

    public Coletavel(int x, int y) {
        super(x, y);
    }

    /** Marca o item como coletado. */
    public void aoColetar() {
        coletado = true;
    }

    public boolean isColetado() {
        return coletado;
    }

    @Override
    public void aoEntrar(JogoCore jogo) {
        if (!coletado) {
            aoColetar();
            jogo.registrarColeta(this);
        }
    }

    @Override
    public String getIdSprite() {
        return "coletavel";
    }

    @Override
    public char getSimbolo() {
        return 'C';
    }
}
