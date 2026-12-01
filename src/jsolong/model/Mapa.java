package jsolong.model;

/**
 * Encapsula a grade de elementos. A matriz é privada: quem está fora só
 * consegue consultar células e o jogador; as alterações passam por métodos
 * visíveis apenas dentro do pacote (usados pelo JogoCore).
 */
public class Mapa {

    private final ElementoMapa[][] grade; // indexada como [y][x]
    private final Jogador jogador;
    private final Saida saida;
    private final int totalColetaveis;

    Mapa(ElementoMapa[][] grade, Jogador jogador, Saida saida) {
        this.grade = grade;
        this.jogador = jogador;
        this.saida = saida;

        int total = 0;
        for (ElementoMapa[] linha : grade) {
            for (ElementoMapa elemento : linha) {
                if (elemento instanceof Coletavel) {
                    total++;
                }
            }
        }
        this.totalColetaveis = total;
    }

    public int getLargura() {
        return grade[0].length;
    }

    public int getAltura() {
        return grade.length;
    }

    public boolean dentroDosLimites(int x, int y) {
        return x >= 0 && y >= 0 && x < getLargura() && y < getAltura();
    }

    public ElementoMapa getElemento(int x, int y) {
        if (!dentroDosLimites(x, y)) {
            throw new IllegalArgumentException("Posição fora do mapa: (" + x + ", " + y + ")");
        }
        return grade[y][x];
    }

    public Jogador getJogador() {
        return jogador;
    }

    public Saida getSaida() {
        return saida;
    }

    public int getTotalColetaveis() {
        return totalColetaveis;
    }

    /** Move o jogador (a validação de colisão é feita pelo JogoCore). */
    void moverJogador(int x, int y) {
        jogador.setPosicao(x, y);
    }

    /** Troca o elemento da célula por um espaço vazio (item coletado). */
    void removerElemento(int x, int y) {
        grade[y][x] = new Vazio(x, y);
    }
}
