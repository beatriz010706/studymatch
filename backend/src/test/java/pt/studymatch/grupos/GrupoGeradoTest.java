package pt.studymatch.grupos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Testa os indicadores e o texto de explicação de um grupo (o que aparece no ecrã).
 */
class GrupoGeradoTest {

    @Test
    void guardaOsIndicadoresDefinidos() {
        GrupoGerado grupo = new GrupoGerado(2);
        grupo.definirIndicadores(0.8, 0.65, 0.75, 1);

        assertEquals(2, grupo.getNumero());
        assertEquals(0.8, grupo.getPontuacao(), 0.0001);
        assertEquals(0.65, grupo.getMediaDoGrupo(), 0.0001);
        assertEquals(0.75, grupo.getCoberturaCompetencias(), 0.0001);
        assertEquals(1, grupo.getNumeroColdStart());
    }

    @Test
    void explicacaoIndicaNumeroCoberturaEColdStart() {
        GrupoGerado grupo = new GrupoGerado(3);
        grupo.definirIndicadores(0.8, 0.65, 0.75, 1);

        String explicacao = grupo.explicar();

        assertTrue(explicacao.startsWith("Grupo 3:"), explicacao);
        assertTrue(explicacao.contains("cobertura de competências 75%"), explicacao);
        assertTrue(explicacao.contains("cold start: 1"), explicacao);
    }

    @Test
    void grupoNovoComecaSemMembros() {
        assertTrue(new GrupoGerado(1).getMembros().isEmpty());
    }
}
