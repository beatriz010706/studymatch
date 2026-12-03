package pt.studymatch.grupos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Normalização dos pesos do matching: a pontuação de um grupo nunca passa de 1,
 * mesmo que o utilizador ponha todos os pesos no máximo.
 */
class PesosMatchingTest {

    @Test
    void pesosQueJaSomamUmNaoMudam() {
        PesosMatching pesos = PesosMatching.padrao();
        assertEquals(0.5, pesos.getPesoCobertura(), 0.0001);
        assertEquals(0.3, pesos.getPesoEquilibrio(), 0.0001);
        assertEquals(0.2, pesos.getPesoColdStart(), 0.0001);
    }

    @Test
    void todosNoMaximoPassamAUmTercoCada() {
        PesosMatching pesos = new PesosMatching(1.0, 1.0, 1.0, 0.6);
        assertEquals(1.0 / 3, pesos.getPesoCobertura(), 0.0001);
        assertEquals(1.0 / 3, pesos.getPesoEquilibrio(), 0.0001);
        assertEquals(1.0 / 3, pesos.getPesoColdStart(), 0.0001);
    }

    @Test
    void mantemAProporcaoEscolhida() {
        // 2 : 1 : 1  →  0,5 : 0,25 : 0,25
        PesosMatching pesos = new PesosMatching(2.0, 1.0, 1.0, 0.6);
        assertEquals(0.5, pesos.getPesoCobertura(), 0.0001);
        assertEquals(0.25, pesos.getPesoEquilibrio(), 0.0001);
        assertEquals(0.25, pesos.getPesoColdStart(), 0.0001);
    }

    @Test
    void naoMudaOLimiarDeCompetencia() {
        assertEquals(0.4, new PesosMatching(1.0, 1.0, 1.0, 0.4).getLimiarCompetencia(), 0.0001);
    }

    @Test
    void todosOsPesosAZeroSaoRecusados() {
        assertThrows(IllegalArgumentException.class, () -> new PesosMatching(0.0, 0.0, 0.0, 0.6));
    }

    @Test
    void pontuacaoNuncaPassaDeUmComPesosNoMaximo() {
        // grupo perfeito (cobre tudo e tem a média global) com todos os pesos no máximo
        List<EstudanteParaMatching> membros = List.of(
                new EstudanteParaMatching(1L, "A", 0.7, Map.of("BD", 0.9, "WEB", 0.9), false),
                new EstudanteParaMatching(2L, "B", 0.7, Map.of("BD", 0.9, "WEB", 0.9), false),
                new EstudanteParaMatching(3L, "C", 0.7, Map.of("BD", 0.9, "WEB", 0.9), false),
                new EstudanteParaMatching(4L, "D", 0.7, Map.of("BD", 0.9, "WEB", 0.9), false));
        double pontuacao = new GeradorGrupos(new PesosMatching(1.0, 1.0, 1.0, 0.6), 1L)
                .pontuacaoDoGrupo(membros, 0.7, List.of("BD", "WEB"));

        assertTrue(pontuacao <= 1.0, "pontuação " + pontuacao);
        assertEquals(2.0 / 3, pontuacao, 0.0001); // 1/3 × cobertura 1 + 1/3 × equilíbrio 1
    }
}
