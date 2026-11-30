package pt.studymatch.grupos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Extensão da equipa: pontuação de qualidade de um grupo com pesos configuráveis.
 * Pontuação = pesoCobertura × cobertura + pesoEquilibrio × equilíbrio − pesoColdStart × penalização.
 */
class PontuacaoGrupoTest {

    private static final List<String> COMPETENCIAS = List.of("BD", "WEB");
    private static final double MEDIA_GLOBAL = 0.7;

    private static EstudanteParaMatching estudante(long id, double media, double bd, double web, boolean coldStart) {
        return new EstudanteParaMatching(id, "E" + id, media, Map.of("BD", bd, "WEB", web), coldStart);
    }

    private static double pontuar(PesosMatching pesos, List<EstudanteParaMatching> membros) {
        return new GeradorGrupos(pesos, 1L).pontuacaoDoGrupo(membros, MEDIA_GLOBAL, COMPETENCIAS);
    }

    @Test
    void pesosPadraoSaoOsDocumentados() {
        PesosMatching padrao = PesosMatching.padrao();
        assertEquals(0.5, padrao.getPesoCobertura(), 0.0001);
        assertEquals(0.3, padrao.getPesoEquilibrio(), 0.0001);
        assertEquals(0.2, padrao.getPesoColdStart(), 0.0001);
        assertEquals(0.6, padrao.getLimiarCompetencia(), 0.0001);
    }

    @Test
    void grupoIdealTemPontuacaoMaxima() {
        // cobre BD e WEB, média igual à global, sem cold start: 0,5 × 1 + 0,3 × 1 = 0,8
        List<EstudanteParaMatching> membros = List.of(
                estudante(1, 0.7, 0.9, 0.1, false), estudante(2, 0.7, 0.1, 0.9, false),
                estudante(3, 0.7, 0.2, 0.2, false), estudante(4, 0.7, 0.2, 0.2, false));
        assertEquals(0.8, pontuar(PesosMatching.padrao(), membros), 0.0001);
    }

    @Test
    void competenciaAbaixoDoLimiarNaoContaComoCoberta() {
        // WEB no máximo 0,5 (< 0,6): cobertura 50% → 0,5 × 0,5 + 0,3 = 0,55
        List<EstudanteParaMatching> membros = List.of(
                estudante(1, 0.7, 0.9, 0.5, false), estudante(2, 0.7, 0.1, 0.4, false),
                estudante(3, 0.7, 0.2, 0.2, false), estudante(4, 0.7, 0.2, 0.2, false));
        assertEquals(0.55, pontuar(PesosMatching.padrao(), membros), 0.0001);
    }

    @Test
    void limiarConfiguravelMudaACobertura() {
        // com limiar 0,4 a WEB (0,5) já conta: cobertura 100% → 0,8
        List<EstudanteParaMatching> membros = List.of(
                estudante(1, 0.7, 0.9, 0.5, false), estudante(2, 0.7, 0.1, 0.4, false),
                estudante(3, 0.7, 0.2, 0.2, false), estudante(4, 0.7, 0.2, 0.2, false));
        assertEquals(0.8, pontuar(new PesosMatching(0.5, 0.3, 0.2, 0.4), membros), 0.0001);
    }

    @Test
    void mediaAfastadaDaGlobalReduzOEquilibrio() {
        // média do grupo 0,5 vs global 0,7: equilíbrio 0,8 → 0,5 + 0,3 × 0,8 = 0,74
        List<EstudanteParaMatching> membros = List.of(
                estudante(1, 0.5, 0.9, 0.1, false), estudante(2, 0.5, 0.1, 0.9, false),
                estudante(3, 0.5, 0.2, 0.2, false), estudante(4, 0.5, 0.2, 0.2, false));
        assertEquals(0.74, pontuar(PesosMatching.padrao(), membros), 0.0001);
    }

    @Test
    void umSoEstudanteColdStartNaoEPenalizado() {
        List<EstudanteParaMatching> membros = List.of(
                estudante(1, 0.7, 0.9, 0.1, true), estudante(2, 0.7, 0.1, 0.9, false),
                estudante(3, 0.7, 0.2, 0.2, false), estudante(4, 0.7, 0.2, 0.2, false));
        assertEquals(0.8, pontuar(PesosMatching.padrao(), membros), 0.0001);
    }

    @Test
    void doisEstudantesColdStartNoMesmoGrupoSaoPenalizados() {
        // penalização (2 − 1) / 4 = 0,25 → 0,8 − 0,2 × 0,25 = 0,75
        List<EstudanteParaMatching> membros = List.of(
                estudante(1, 0.7, 0.9, 0.1, true), estudante(2, 0.7, 0.1, 0.9, true),
                estudante(3, 0.7, 0.2, 0.2, false), estudante(4, 0.7, 0.2, 0.2, false));
        assertEquals(0.75, pontuar(PesosMatching.padrao(), membros), 0.0001);
    }

    @Test
    void pesosConfiguradosMudamOQueEValorizado() {
        // só o equilíbrio conta: um grupo sem cobertura mas com média igual à global vale 1,0
        List<EstudanteParaMatching> membros = List.of(
                estudante(1, 0.7, 0.1, 0.1, false), estudante(2, 0.7, 0.1, 0.1, false),
                estudante(3, 0.7, 0.1, 0.1, false), estudante(4, 0.7, 0.1, 0.1, false));
        assertEquals(1.0, pontuar(new PesosMatching(0.0, 1.0, 0.0, 0.6), membros), 0.0001);
        assertTrue(pontuar(PesosMatching.padrao(), membros) < 1.0);
    }

    @Test
    void pesoNegativoERecusado() {
        assertThrows(IllegalArgumentException.class, () -> new PesosMatching(-0.1, 0.3, 0.2, 0.6));
        assertThrows(IllegalArgumentException.class, () -> new PesosMatching(0.5, -0.3, 0.2, 0.6));
        assertThrows(IllegalArgumentException.class, () -> new PesosMatching(0.5, 0.3, -0.2, 0.6));
    }
}
