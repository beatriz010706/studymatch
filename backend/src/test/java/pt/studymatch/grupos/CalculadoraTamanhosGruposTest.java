package pt.studymatch.grupos;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CalculadoraTamanhosGruposTest {

    private final CalculadoraTamanhosGrupos calculadora = new CalculadoraTamanhosGrupos();

    @Test
    void vinteETresEstudantesDaCincoCincoCincoQuatroQuatro() {
        assertArrayEquals(new int[]{5, 5, 5, 4, 4}, calculadora.calcular(23));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 6, 7, 11})
    void configuracoesImpossiveisLancamExcecao(int numero) {
        assertThrows(ConfiguracaoImpossivelException.class, () -> calculadora.calcular(numero));
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 8, 9, 10, 12, 13, 17, 23, 40, 99})
    void todosOsGruposTemQuatroOuCincoEASomaConfere(int numero) {
        int[] tamanhos = calculadora.calcular(numero);
        int soma = 0;
        for (int tamanho : tamanhos) {
            soma = soma + tamanho;
            // assertTrue do JUnit é sempre verificado (o 'assert' do Java depende da opção -ea da JVM)
            assertTrue(tamanho == 4 || tamanho == 5, "Grupo com " + tamanho + " estudantes para " + numero);
        }
        assertEquals(numero, soma);
    }
}
