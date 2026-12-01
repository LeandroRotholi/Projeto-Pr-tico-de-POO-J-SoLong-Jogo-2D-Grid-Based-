package jsolong;

import java.io.File;
import java.util.Arrays;
import jsolong.model.Direcao;
import jsolong.model.JogoCore;
import jsolong.model.LeitorMapa;
import jsolong.model.MapaInvalidoException;

/**
 * Testes simples, sem bibliotecas externas.
 * Uso: java jsolong.TesteMapas (rodar na pasta raiz do projeto)
 */
public class TesteMapas {

    private static int falhas = 0;

    public static void main(String[] args) throws Exception {
        testarPasta("mapas/validos", true);
        testarPasta("mapas/invalidos", false);
        testarCasosEspeciais();
        testarJogabilidade();

        System.out.println();
        if (falhas == 0) {
            System.out.println("Todos os testes passaram.");
        } else {
            System.out.println(falhas + " teste(s) falharam.");
            System.exit(1);
        }
    }

    private static void testarPasta(String pasta, boolean esperaValido) {
        File[] arquivos = new File(pasta).listFiles((dir, nome) -> nome.endsWith(".ber"));
        if (arquivos == null || arquivos.length == 0) {
            registrar(false, "Nenhum mapa encontrado em " + pasta);
            return;
        }
        Arrays.sort(arquivos);

        for (File arquivo : arquivos) {
            try {
                LeitorMapa.carregar(arquivo.getPath());
                registrar(esperaValido, arquivo.getPath() + " -> carregou");
            } catch (MapaInvalidoException e) {
                registrar(!esperaValido, arquivo.getPath() + " -> " + e.getMessage());
            }
        }
    }

    private static void testarCasosEspeciais() {
        try {
            LeitorMapa.carregar("mapas/nao_existe.ber");
            registrar(false, "arquivo inexistente deveria falhar");
        } catch (MapaInvalidoException e) {
            registrar(true, "arquivo inexistente -> " + e.getMessage());
        }

        try {
            LeitorMapa.carregar("README.md");
            registrar(false, "extensão errada deveria falhar");
        } catch (MapaInvalidoException e) {
            registrar(true, "extensão errada -> " + e.getMessage());
        }
    }

    private static void testarJogabilidade() throws MapaInvalidoException {
        // Mapa 1: corredor P0C0E
        JogoCore jogo1 = new JogoCore(LeitorMapa.carregar("mapas/validos/mapa1.ber"));
        registrar(!jogo1.mover(Direcao.ESQUERDA), "bater na parede é bloqueado");
        registrar(jogo1.getMovimentos() == 0, "movimento bloqueado não conta passo");
        jogar(jogo1, "DDDD");
        registrar(jogo1.isVitoria(), "mapa1: vitória ao chegar na saída com todos os itens");
        registrar(jogo1.getMovimentos() == 4, "mapa1: 4 movimentos");

        // Mapa 2: chegar na saída antes de pegar tudo NÃO vence
        JogoCore jogo2 = new JogoCore(LeitorMapa.carregar("mapas/validos/mapa2.ber"));
        jogar(jogo2, "SSSSDDDDDDW");
        registrar(!jogo2.isVitoria(), "mapa2: tocar na saída com itens faltando não vence");
        registrar(jogo2.getColetaveisRestantes() == 2, "mapa2: faltam 2 itens");
        jogar(jogo2, "SAAAAAAWWDAWWDDDDDAAAAASSSSDDDDDDW");
        registrar(jogo2.getColetaveisRestantes() == 0, "mapa2: todos os itens coletados");
        registrar(jogo2.isVitoria(), "mapa2: vitória após coletar tudo");
        registrar(jogo2.getMovimentos() == 45, "mapa2: 45 movimentos (" + jogo2.getMovimentos() + ")");
        registrar(!jogo2.mover(Direcao.CIMA), "depois da vitória o jogo não aceita movimentos");
    }

    /** W = cima, S = baixo, A = esquerda, D = direita. */
    private static void jogar(JogoCore jogo, String comandos) {
        for (char c : comandos.toCharArray()) {
            switch (c) {
                case 'W' -> jogo.mover(Direcao.CIMA);
                case 'S' -> jogo.mover(Direcao.BAIXO);
                case 'A' -> jogo.mover(Direcao.ESQUERDA);
                case 'D' -> jogo.mover(Direcao.DIREITA);
                default -> throw new IllegalArgumentException("Comando inválido: " + c);
            }
        }
    }

    private static void registrar(boolean passou, String descricao) {
        System.out.println((passou ? "[OK]    " : "[FALHA] ") + descricao);
        if (!passou) {
            falhas++;
        }
    }
}
