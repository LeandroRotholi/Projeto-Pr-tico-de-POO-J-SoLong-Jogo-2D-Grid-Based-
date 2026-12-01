package jsolong.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Classe utilitária que lê o arquivo .ber, valida todas as regras e devolve
 * um Mapa pronto. Qualquer problema vira uma MapaInvalidoException com
 * mensagem clara.
 */
public final class LeitorMapa {

    private static final String CARACTERES_VALIDOS = "01CEP";

    private LeitorMapa() {
    }

    public static Mapa carregar(String caminho) throws MapaInvalidoException {
        if (!caminho.toLowerCase().endsWith(".ber")) {
            throw new MapaInvalidoException("O arquivo do mapa precisa ter a extensão .ber: " + caminho);
        }

        List<String> linhas = lerLinhas(caminho);
        validarFormato(linhas);
        validarBordas(linhas);
        validarElementos(linhas);
        validarCaminho(linhas);
        return construir(linhas);
    }

    // ---------- Etapa 1: leitura do disco ----------

    private static List<String> lerLinhas(String caminho) throws MapaInvalidoException {
        List<String> linhas;
        try {
            linhas = Files.readAllLines(Path.of(caminho), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new MapaInvalidoException("Arquivo não encontrado: " + caminho, e);
        } catch (IOException e) {
            throw new MapaInvalidoException("Erro ao ler o arquivo " + caminho + ": " + e.getMessage(), e);
        }

        // ignora linhas em branco no final do arquivo
        while (!linhas.isEmpty() && linhas.get(linhas.size() - 1).isEmpty()) {
            linhas = linhas.subList(0, linhas.size() - 1);
        }
        if (linhas.isEmpty()) {
            throw new MapaInvalidoException("O arquivo do mapa está vazio.");
        }
        return linhas;
    }

    // ---------- Etapa 2: retangular e só com caracteres válidos ----------

    private static void validarFormato(List<String> linhas) throws MapaInvalidoException {
        int largura = linhas.get(0).length();

        for (int y = 0; y < linhas.size(); y++) {
            String linha = linhas.get(y);

            if (linha.isEmpty()) {
                throw new MapaInvalidoException("Linha " + (y + 1) + " está em branco no meio do mapa.");
            }
            if (linha.length() != largura) {
                throw new MapaInvalidoException("O mapa não é retangular: a linha " + (y + 1)
                        + " tem " + linha.length() + " colunas, mas a primeira tem " + largura + ".");
            }
            for (int x = 0; x < linha.length(); x++) {
                char c = linha.charAt(x);
                if (CARACTERES_VALIDOS.indexOf(c) < 0) {
                    throw new MapaInvalidoException("Caractere inválido '" + c + "' na linha "
                            + (y + 1) + ", coluna " + (x + 1) + ". Use apenas 0, 1, C, E e P.");
                }
            }
        }
    }

    // ---------- Etapa 3: cercado por paredes ----------

    private static void validarBordas(List<String> linhas) throws MapaInvalidoException {
        int altura = linhas.size();
        int largura = linhas.get(0).length();

        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                boolean naBorda = y == 0 || y == altura - 1 || x == 0 || x == largura - 1;
                if (naBorda && linhas.get(y).charAt(x) != '1') {
                    throw new MapaInvalidoException("O mapa precisa ser cercado por paredes (1): "
                            + "linha " + (y + 1) + ", coluna " + (x + 1) + " está na borda e não é parede.");
                }
            }
        }
    }

    // ---------- Etapa 4: exatamente 1 P, exatamente 1 E, pelo menos 1 C ----------

    private static void validarElementos(List<String> linhas) throws MapaInvalidoException {
        int jogadores = 0;
        int saidas = 0;
        int coletaveis = 0;

        for (String linha : linhas) {
            for (char c : linha.toCharArray()) {
                if (c == 'P') {
                    jogadores++;
                } else if (c == 'E') {
                    saidas++;
                } else if (c == 'C') {
                    coletaveis++;
                }
            }
        }

        if (jogadores != 1) {
            throw new MapaInvalidoException("O mapa precisa ter exatamente 1 posição inicial (P), mas tem " + jogadores + ".");
        }
        if (saidas != 1) {
            throw new MapaInvalidoException("O mapa precisa ter exatamente 1 saída (E), mas tem " + saidas + ".");
        }
        if (coletaveis < 1) {
            throw new MapaInvalidoException("O mapa precisa ter pelo menos 1 coletável (C).");
        }
    }

    // ---------- Etapa 5: Flood Fill (busca em largura) ----------

    private static void validarCaminho(List<String> linhas) throws MapaInvalidoException {
        int altura = linhas.size();
        int largura = linhas.get(0).length();
        boolean[][] visitado = new boolean[altura][largura];
        Deque<int[]> fila = new ArrayDeque<>();

        // acha o P e começa o preenchimento a partir dele
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                if (linhas.get(y).charAt(x) == 'P') {
                    visitado[y][x] = true;
                    fila.add(new int[] {x, y});
                }
            }
        }

        int[][] vizinhos = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        while (!fila.isEmpty()) {
            int[] atual = fila.poll();
            for (int[] v : vizinhos) {
                int nx = atual[0] + v[0];
                int ny = atual[1] + v[1];
                // as bordas já foram validadas como paredes, então nx/ny nunca saem do mapa
                if (linhas.get(ny).charAt(nx) != '1' && !visitado[ny][nx]) {
                    visitado[ny][nx] = true;
                    fila.add(new int[] {nx, ny});
                }
            }
        }

        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                char c = linhas.get(y).charAt(x);
                if (c == 'C' && !visitado[y][x]) {
                    throw new MapaInvalidoException("Não existe caminho válido: o coletável da linha "
                            + (y + 1) + ", coluna " + (x + 1) + " é inalcançável.");
                }
                if (c == 'E' && !visitado[y][x]) {
                    throw new MapaInvalidoException("Não existe caminho válido: a saída (E) é inalcançável.");
                }
            }
        }
    }

    // ---------- Etapa 6: transforma caracteres em objetos ----------

    private static Mapa construir(List<String> linhas) {
        int altura = linhas.size();
        int largura = linhas.get(0).length();
        ElementoMapa[][] grade = new ElementoMapa[altura][largura];
        Jogador jogador = null;
        Saida saida = null;

        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                switch (linhas.get(y).charAt(x)) {
                    case '1' -> grade[y][x] = new Parede(x, y);
                    case 'C' -> grade[y][x] = new Coletavel(x, y);
                    case 'E' -> {
                        saida = new Saida(x, y);
                        grade[y][x] = saida;
                    }
                    case 'P' -> {
                        jogador = new Jogador(x, y);
                        grade[y][x] = new Vazio(x, y); // o jogador é desenhado por cima
                    }
                    default -> grade[y][x] = new Vazio(x, y);
                }
            }
        }
        return new Mapa(grade, jogador, saida);
    }
}
