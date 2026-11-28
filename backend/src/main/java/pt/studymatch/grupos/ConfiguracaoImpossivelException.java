package pt.studymatch.grupos;

/**
 * Lançada quando não existe nenhuma distribuição válida (grupos de 4 ou 5).
 * Acontece para 0, 1, 2, 3, 6, 7 e 11 estudantes.
 */
public class ConfiguracaoImpossivelException extends RuntimeException {

    private final int numeroEstudantes;

    public ConfiguracaoImpossivelException(int numeroEstudantes, String mensagem) {
        super(mensagem);
        this.numeroEstudantes = numeroEstudantes;
    }

    public int getNumeroEstudantes() {
        return numeroEstudantes;
    }
}
