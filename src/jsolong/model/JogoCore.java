package jsolong.model;

/**
 * Gerenciador de estado do jogo: aplica as regras de movimento, colisão,
 * contagem de passos, coletáveis restantes e vitória. Não conhece nada de
 * interface gráfica.
 */
public class JogoCore {

    private final Mapa mapa;
    private int movimentos = 0;
    private int coletaveisRestantes;
    private boolean vitoria = false;

    public JogoCore(Mapa mapa) {
        this.mapa = mapa;
        this.coletaveisRestantes = mapa.getTotalColetaveis();
    }

    /**
     * Tenta mover o jogador.
     *
     * @return true se o movimento aconteceu; false se foi bloqueado
     *         (parede, limite do mapa ou jogo já vencido).
     */
    public boolean mover(Direcao direcao) {
        if (vitoria) {
            return false;
        }

        Jogador jogador = mapa.getJogador();
        int novoX = jogador.getX() + direcao.getDx();
        int novoY = jogador.getY() + direcao.getDy();

        if (!mapa.dentroDosLimites(novoX, novoY)) {
            return false;
        }

        ElementoMapa destino = mapa.getElemento(novoX, novoY);
        if (destino.bloqueiaPassagem()) {
            return false;
        }

        mapa.moverJogador(novoX, novoY);
        movimentos++;
        destino.aoEntrar(this); // polimorfismo: cada elemento reage a seu modo
        return true;
    }

    /** Chamado por um Coletavel quando é pego. */
    void registrarColeta(Coletavel coletavel) {
        mapa.removerElemento(coletavel.getX(), coletavel.getY());
        coletaveisRestantes--;
        if (coletaveisRestantes == 0) {
            mapa.getSaida().abrir();
        }
    }

    /** Chamado pela Saida quando o jogador escapa. */
    void marcarVitoria() {
        vitoria = true;
    }

    public Mapa getMapa() {
        return mapa;
    }

    public int getMovimentos() {
        return movimentos;
    }

    public int getColetaveisRestantes() {
        return coletaveisRestantes;
    }

    public int getColetaveisPegos() {
        return mapa.getTotalColetaveis() - coletaveisRestantes;
    }

    public boolean isVitoria() {
        return vitoria;
    }
}
