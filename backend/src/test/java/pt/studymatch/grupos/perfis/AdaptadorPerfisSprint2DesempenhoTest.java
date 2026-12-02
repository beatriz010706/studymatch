package pt.studymatch.grupos.perfis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pt.studymatch.dto.PerfilResponse;
import pt.studymatch.grupos.EstudanteParaMatching;
import pt.studymatch.model.Estudante;
import pt.studymatch.repository.AutoDeclaracaoRepository;
import pt.studymatch.repository.CompetenciaRepository;
import pt.studymatch.repository.ContribuicaoUCRepository;
import pt.studymatch.repository.EstudanteRepository;
import pt.studymatch.repository.InscricaoRepository;
import pt.studymatch.service.PerfilService;

/**
 * Regressão de desempenho: numa geração, os dados comuns (contribuições e competências)
 * são lidos uma única vez, seja qual for o número de estudantes.
 */
@ExtendWith(MockitoExtension.class)
class AdaptadorPerfisSprint2DesempenhoTest {

    @Mock
    private EstudanteRepository estudanteRepository;
    @Mock
    private InscricaoRepository inscricaoRepository;
    @Mock
    private ContribuicaoUCRepository contribuicaoUCRepository;
    @Mock
    private CompetenciaRepository competenciaRepository;
    @Mock
    private AutoDeclaracaoRepository autoDeclaracaoRepository;
    @Mock
    private PerfilService perfilService;

    @InjectMocks
    private AdaptadorPerfisSprint2 adaptador;

    @Test
    void dadosComunsSaoLidosUmaSoVezPorGeracao() {
        List<Long> ids = List.of(1L, 2L, 3L);
        List<Estudante> estudantes = List.of(estudante(1L, "Ana"), estudante(2L, "Rui"), estudante(3L, "Eva"));
        when(estudanteRepository.findAllById(ids)).thenReturn(estudantes);
        when(perfilService.montarPerfil(anyLong(), anyList(), anyList(), anyList(), anyMap()))
                .thenReturn(new PerfilResponse(1L, 0.5, List.of()));

        List<EstudanteParaMatching> resultado = adaptador.obterParaMatching(ids);

        assertEquals(3, resultado.size());
        verify(contribuicaoUCRepository, times(1)).findAll();
        verify(competenciaRepository, times(1)).findAllByOrderByIdAsc();
        verify(inscricaoRepository, times(3)).findByEstudanteId(anyLong());
        verify(perfilService, never()).obterPerfil(anyLong());
    }

    private static Estudante estudante(Long id, String nome) {
        Estudante estudante = mock(Estudante.class);
        when(estudante.getId()).thenReturn(id);
        when(estudante.getNome()).thenReturn(nome);
        return estudante;
    }
}
