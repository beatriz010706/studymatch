package pt.studymatch.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pt.studymatch.model.AutoDeclaracao;
import pt.studymatch.model.Competencia;
import pt.studymatch.model.Estudante;
import pt.studymatch.model.Inscricao;
import pt.studymatch.model.UnidadeCurricular;
import pt.studymatch.repository.AutoDeclaracaoRepository;
import pt.studymatch.repository.CompetenciaRepository;
import pt.studymatch.repository.EstudanteRepository;
import pt.studymatch.repository.InscricaoRepository;
import pt.studymatch.repository.UnidadeCurricularRepository;

/**
 * Garante que o conjunto de dados da demonstração é o esperado
 * (23 estudantes: 18 com notas em 3 a 5 UCs e 5 só com auto-declaração)
 * e que não é duplicado quando a aplicação volta a arrancar.
 */
@ExtendWith(MockitoExtension.class)
class DadosDemonstracaoTest {

    private static final int ESTUDANTES = 23;
    private static final int COM_NOTAS = 18;
    private static final int COMPETENCIAS = 5;

    @Mock
    private EstudanteRepository estudanteRepository;
    @Mock
    private InscricaoRepository inscricaoRepository;
    @Mock
    private UnidadeCurricularRepository unidadeCurricularRepository;
    @Mock
    private CompetenciaRepository competenciaRepository;
    @Mock
    private AutoDeclaracaoRepository autoDeclaracaoRepository;

    @InjectMocks
    private DadosDemonstracao dadosDemonstracao;

    @Test
    void criaVinteETresEstudantesComNotasECincoEmColdStart() {
        when(estudanteRepository.existsByNumeroAluno("90001")).thenReturn(false);
        when(estudanteRepository.save(any(Estudante.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        when(unidadeCurricularRepository.findAllByOrderByNomeAsc()).thenReturn(lista(UnidadeCurricular.class, 5));
        when(competenciaRepository.findAllByOrderByIdAsc()).thenReturn(lista(Competencia.class, COMPETENCIAS));

        dadosDemonstracao.criarDados();

        verify(estudanteRepository, times(ESTUDANTES)).save(any(Estudante.class));
        // 18 estudantes com notas em 3 a 5 UCs cada
        verify(inscricaoRepository, atLeast(COM_NOTAS * 3)).save(any(Inscricao.class));
        verify(inscricaoRepository, atMost(COM_NOTAS * 5)).save(any(Inscricao.class));
        // 5 estudantes em cold start, cada um com uma auto-declaração por competência
        verify(autoDeclaracaoRepository, times((ESTUDANTES - COM_NOTAS) * COMPETENCIAS)).save(any(AutoDeclaracao.class));
    }

    @Test
    void naoDuplicaSeOsDadosJaExistirem() {
        when(estudanteRepository.existsByNumeroAluno("90001")).thenReturn(true);

        dadosDemonstracao.criarDados();

        verify(estudanteRepository, never()).save(any(Estudante.class));
        verify(inscricaoRepository, never()).save(any(Inscricao.class));
        verify(autoDeclaracaoRepository, never()).save(any(AutoDeclaracao.class));
    }

    private static <T> List<T> lista(Class<T> tipo, int quantidade) {
        List<T> resultado = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            resultado.add(mock(tipo));
        }
        return resultado;
    }
}
