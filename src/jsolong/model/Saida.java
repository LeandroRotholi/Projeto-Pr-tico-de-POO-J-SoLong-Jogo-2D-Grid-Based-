package jsolong.model;

/**
 * Saída do mapa (caractere E). Começa fechada e só abre quando todos os
 * coletáveis foram pegos. Encostar nela aberta faz o jogador vencer.
 */
public class Saida extends ElementoMapa {

    private boolean aberta = false;

    public Saida(int x, int y) {
        super(x, y);
    }

    public boolean isAberta() {
        return aberta;
    }

    /** Abre a saída (chamado pelo JogoCore ao coletar o último item). */
    void abrir() {
        aberta = true;
    }

    /** Retorna true se o jogador consegue escapar agora. */
    public boolean tentarEscapar() {
        return aberta;
    }

    @Override
    public void aoEntrar(JogoCore jogo) {
        if (tentarEscapar()) {
            jogo.marcarVitoria();
        }
    }

    @Override
    public String getIdSprite() {
        return aberta ? "saida_aberta" : "saida_fechada";
    }

    @Override
    public char getSimbolo() {
        return 'E';
    }
}
