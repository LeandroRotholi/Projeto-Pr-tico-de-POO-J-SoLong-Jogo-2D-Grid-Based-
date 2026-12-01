package jsolong.model;

/**
 * Exceção personalizada lançada quando um arquivo .ber não pode ser lido
 * ou quebra alguma regra do mapa (formato, bordas, contagem, caminho).
 */
public class MapaInvalidoException extends Exception {

    public MapaInvalidoException(String mensagem) {
        super(mensagem);
    }

    public MapaInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
