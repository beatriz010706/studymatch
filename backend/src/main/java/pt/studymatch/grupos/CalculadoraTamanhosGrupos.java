package pt.studymatch.grupos;

/**
 * Calcula os tamanhos dos grupos (4 ou 5 estudantes).
 * Usa o MENOR número possível de grupos, o que dá grupos o mais cheios possível.
 * Exemplo: 23 estudantes -> 5 + 5 + 5 + 4 + 4 (nunca 5 + 5 + 5 + 5 + 3).
 */
public class CalculadoraTamanhosGrupos {

    public static final int TAMANHO_MINIMO = 4;
    public static final int TAMANHO_MAXIMO = 5;

    public int[] calcular(int numeroEstudantes) {
        if (numeroEstudantes < TAMANHO_MINIMO) {
            throw new ConfiguracaoImpossivelException(numeroEstudantes,
                    "São necessários pelo menos " + TAMANHO_MINIMO + " estudantes, mas existem " + numeroEstudantes + ".");
        }

        // Menor número de grupos que respeita o máximo de 5 (divisão arredondada para cima)
        int numeroGrupos = numeroEstudantes / TAMANHO_MAXIMO;
        if (numeroEstudantes % TAMANHO_MAXIMO != 0) {
            numeroGrupos = numeroGrupos + 1;
        }

        // Com esse número de grupos, o mínimo de 4 tem de ser respeitado
        if (numeroGrupos * TAMANHO_MINIMO > numeroEstudantes) {
            throw new ConfiguracaoImpossivelException(numeroEstudantes,
                    "Não existe distribuição válida em grupos de 4 ou 5 para " + numeroEstudantes + " estudantes.");
        }

        int tamanhoBase = numeroEstudantes / numeroGrupos;
        int gruposComMaisUm = numeroEstudantes % numeroGrupos;

        int[] tamanhos = new int[numeroGrupos];
        for (int indice = 0; indice < numeroGrupos; indice = indice + 1) {
            if (indice < gruposComMaisUm) {
                tamanhos[indice] = tamanhoBase + 1;
            } else {
                tamanhos[indice] = tamanhoBase;
            }
        }
        return tamanhos;
    }
}
