package pt.studymatch.grupos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GeradorGruposTest {

    private List<EstudanteParaMatching> criarEstudantes(int quantidade, int cadaNColdStart) {
        String[] competencias = {"Java", "SQL", "React", "UML", "Testes"};
        Random aleatorio = new Random(1);
        List<EstudanteParaMatching> lista = new ArrayList<>();
        for (long id = 1; id <= quantidade; id = id + 1) {
            Map<String, Double> mapa = new HashMap<>();
            for (String competencia : competencias) {
                mapa.put(competencia, aleatorio.nextDouble());
            }
            boolean coldStart = cadaNColdStart > 0 && id % cadaNColdStart == 0;
            lista.add(new EstudanteParaMatching(id, "Estudante " + id, aleatorio.nextDouble(), mapa, coldStart));
        }
        return lista;
    }

    @Test
    void todosOsEstudantesFicamNumUnicoGrupo() {
        List<GrupoGerado> grupos = new GeradorGrupos(PesosMatching.padrao(), 42L).gerar(criarEstudantes(23, 0));
        Set<Long> ids = new HashSet<>();
        int total = 0;
        for (GrupoGerado grupo : grupos) {
            for (EstudanteParaMatching membro : grupo.getMembros()) {
                ids.add(membro.getId());
                total = total + 1;
            }
        }
        assertEquals(23, total);
        assertEquals(23, ids.size());
    }

    @Test
    void gruposTemQuatroOuCincoEstudantes() {
        List<GrupoGerado> grupos = new GeradorGrupos(PesosMatching.padrao(), 42L).gerar(criarEstudantes(23, 0));
        for (GrupoGerado grupo : grupos) {
            int tamanho = grupo.getMembros().size();
            assertTrue(tamanho == 4 || tamanho == 5);
        }
    }

    @Test
    void estudanteDuplicadoLancaExcecao() {
        List<EstudanteParaMatching> lista = criarEstudantes(8, 0);
        lista.add(lista.get(0));
        assertThrows(IllegalArgumentException.class,
                () -> new GeradorGrupos(PesosMatching.padrao(), 42L).gerar(lista));
    }

    @Test
    void numeroImpossivelDeEstudantesLancaExcecaoExplicita() {
        assertThrows(ConfiguracaoImpossivelException.class,
                () -> new GeradorGrupos(PesosMatching.padrao(), 42L).gerar(criarEstudantes(11, 0)));
    }

    @Test
    void mesmaSementeDaOsMesmosGrupos() {
        List<EstudanteParaMatching> lista = criarEstudantes(23, 5);
        List<GrupoGerado> primeira = new GeradorGrupos(PesosMatching.padrao(), 7L).gerar(lista);
        List<GrupoGerado> segunda = new GeradorGrupos(PesosMatching.padrao(), 7L).gerar(lista);
        for (int indice = 0; indice < primeira.size(); indice = indice + 1) {
            List<EstudanteParaMatching> a = primeira.get(indice).getMembros();
            List<EstudanteParaMatching> b = segunda.get(indice).getMembros();
            for (int posicao = 0; posicao < a.size(); posicao = posicao + 1) {
                assertEquals(a.get(posicao).getId(), b.get(posicao).getId());
            }
        }
    }

    @Test
    void coldStartFicamEspalhadosPeloGrupos() {
        // 4 estudantes cold start e 5 grupos: nenhum grupo deve ter mais do que 1
        List<GrupoGerado> grupos = new GeradorGrupos(PesosMatching.padrao(), 42L).gerar(criarEstudantes(23, 6));
        for (GrupoGerado grupo : grupos) {
            assertTrue(grupo.getNumeroColdStart() <= 1);
        }
    }

    @Test
    void cadaGrupoTemExplicacao() {
        List<GrupoGerado> grupos = new GeradorGrupos(PesosMatching.padrao(), 42L).gerar(criarEstudantes(12, 0));
        for (GrupoGerado grupo : grupos) {
            assertTrue(grupo.explicar().contains("cobertura"));
        }
    }
}
