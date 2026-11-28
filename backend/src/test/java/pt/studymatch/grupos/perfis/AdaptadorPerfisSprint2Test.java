package pt.studymatch.grupos.perfis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import pt.studymatch.dto.CompetenciaPerfilResponse;
import pt.studymatch.dto.PerfilResponse;
import pt.studymatch.grupos.EstudanteParaMatching;
import pt.studymatch.model.perfil.OrigemEvidencia;

/**
 * Testa a conversão do perfil do Sprint 2 para o formato usado na formação de grupos,
 * incluindo a interação com o cold start.
 */
class AdaptadorPerfisSprint2Test {

    private static CompetenciaPerfilResponse competencia(String codigo, Double nivel, OrigemEvidencia origem) {
        return new CompetenciaPerfilResponse(codigo, codigo, nivel, 0.5, origem, List.of());
    }

    @Test
    void estudanteComNotasUsaMediaDasNotasENaoEColdStart() {
        PerfilResponse perfil = new PerfilResponse(1L, 0.6, List.of(
                competencia("BD", 80.0, OrigemEvidencia.ACADEMICA),
                competencia("PROG", 70.0, OrigemEvidencia.ACADEMICA)));

        EstudanteParaMatching resultado = AdaptadorPerfisSprint2.converter(1L, "Ana", List.of(16.0, 12.0), perfil);

        assertEquals(0.7, resultado.getMediaNormalizada(), 0.0001); // (16 + 12) / 2 / 20
        assertEquals(0.8, resultado.getCompetencias().get("BD"), 0.0001);
        assertEquals(0.7, resultado.getCompetencias().get("PROG"), 0.0001);
        assertFalse(resultado.isColdStart());
    }

    @Test
    void coldStartPuroUsaNiveisEstimadosPelaAutoDeclaracao() {
        PerfilResponse perfil = new PerfilResponse(2L, 0.0, List.of(
                competencia("BD", 60.0, OrigemEvidencia.AUTO_DECLARADA),
                competencia("WEB", 100.0, OrigemEvidencia.AUTO_DECLARADA)));

        EstudanteParaMatching resultado = AdaptadorPerfisSprint2.converter(2L, "Rui", List.of(), perfil);

        assertTrue(resultado.isColdStart());
        assertEquals(0.8, resultado.getMediaNormalizada(), 0.0001); // (0,6 + 1,0) / 2
    }

    @Test
    void semNotasNemAutoDeclaracaoUsaMediaNeutraEIgnoraDesconhecidas() {
        PerfilResponse perfil = new PerfilResponse(3L, 0.0, List.of(
                competencia("BD", null, OrigemEvidencia.DESCONHECIDA)));

        EstudanteParaMatching resultado = AdaptadorPerfisSprint2.converter(3L, "Eva", List.of(), perfil);

        assertTrue(resultado.isColdStart());
        assertEquals(AdaptadorPerfisSprint2.MEDIA_NEUTRA, resultado.getMediaNormalizada(), 0.0001);
        assertTrue(resultado.getCompetencias().isEmpty());
    }

    @Test
    void maturidadeNoLimiarJaNaoEColdStart() {
        PerfilResponse perfil = new PerfilResponse(4L, AdaptadorPerfisSprint2.LIMIAR_MATURIDADE_COLD_START, List.of(
                competencia("ALG", 50.0, OrigemEvidencia.ACADEMICA)));

        EstudanteParaMatching resultado = AdaptadorPerfisSprint2.converter(4L, "Leo", List.of(10.0), perfil);

        assertFalse(resultado.isColdStart());
    }
}
