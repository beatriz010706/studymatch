package pt.studymatch.grupos.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.studymatch.grupos.ConfiguracaoImpossivelException;
import pt.studymatch.grupos.EstudanteParaMatching;
import pt.studymatch.grupos.api.ContextoResposta;
import pt.studymatch.grupos.api.CriarContextoPedido;
import pt.studymatch.grupos.api.GeracaoResposta;
import pt.studymatch.grupos.api.GerarGruposPedido;
import pt.studymatch.grupos.api.GrupoResposta;
import pt.studymatch.grupos.api.PesosPedido;
import pt.studymatch.grupos.perfis.PerfilEstudanteProvider;
import pt.studymatch.grupos.persistencia.ContextoGrupos;
import pt.studymatch.grupos.persistencia.ContextoGruposRepositorio;
import pt.studymatch.grupos.persistencia.GeracaoGrupos;
import pt.studymatch.grupos.persistencia.GeracaoGruposRepositorio;
import pt.studymatch.service.RecursoNaoEncontradoException;

@ExtendWith(MockitoExtension.class)
class ServicoGruposTest {

    @Mock
    private ContextoGruposRepositorio contextoRepositorio;
    @Mock
    private GeracaoGruposRepositorio geracaoRepositorio;
    @Mock
    private PerfilEstudanteProvider perfis;

    private ServicoGrupos criarServico() {
        return new ServicoGrupos(contextoRepositorio, geracaoRepositorio, perfis);
    }

    private List<Long> idsDe1Ate(int quantidade) {
        List<Long> ids = new ArrayList<>();
        for (long id = 1; id <= quantidade; id = id + 1) {
            ids.add(id);
        }
        return ids;
    }

    private List<EstudanteParaMatching> estudantes(int quantidade) {
        Random aleatorio = new Random(3);
        List<EstudanteParaMatching> lista = new ArrayList<>();
        for (long id = 1; id <= quantidade; id = id + 1) {
            Map<String, Double> competencias = new HashMap<>();
            competencias.put("Java", aleatorio.nextDouble());
            competencias.put("SQL", aleatorio.nextDouble());
            lista.add(new EstudanteParaMatching(id, "Estudante " + id, aleatorio.nextDouble(), competencias, id % 6 == 0));
        }
        return lista;
    }

    private ContextoGrupos contextoCom(int quantidade) {
        ContextoGrupos contexto = new ContextoGrupos();
        contexto.setId(1L);
        contexto.setNome("Software Quality");
        contexto.setEstudanteIds(idsDe1Ate(quantidade));
        return contexto;
    }

    // ---------------------------------------------------------- criar contexto

    @Test
    void nomeVazioLancaPedidoInvalido() {
        ServicoGrupos servico = criarServico();
        assertThrows(PedidoInvalidoException.class,
                () -> servico.criarContexto(new CriarContextoPedido("   ", idsDe1Ate(8))));
        verify(contextoRepositorio, never()).save(any());
    }

    @Test
    void listaVaziaLancaPedidoInvalido() {
        ServicoGrupos servico = criarServico();
        assertThrows(PedidoInvalidoException.class,
                () -> servico.criarContexto(new CriarContextoPedido("Contexto", new ArrayList<>())));
    }

    @Test
    void idsDuplicadosLancaPedidoInvalido() {
        ServicoGrupos servico = criarServico();
        List<Long> ids = new ArrayList<>(idsDe1Ate(5));
        ids.add(3L);
        assertThrows(PedidoInvalidoException.class,
                () -> servico.criarContexto(new CriarContextoPedido("Contexto", ids)));
    }

    @Test
    void idNegativoLancaPedidoInvalido() {
        ServicoGrupos servico = criarServico();
        List<Long> ids = new ArrayList<>(idsDe1Ate(4));
        ids.add(-7L);
        assertThrows(PedidoInvalidoException.class,
                () -> servico.criarContexto(new CriarContextoPedido("Contexto", ids)));
    }

    @Test
    void estudanteInexistenteLancaPedidoInvalido() {
        List<Long> ids = idsDe1Ate(5);
        when(perfis.filtrarInexistentes(ids)).thenReturn(List.of(99L));
        ServicoGrupos servico = criarServico();
        assertThrows(PedidoInvalidoException.class,
                () -> servico.criarContexto(new CriarContextoPedido("Contexto", ids)));
    }

    @Test
    void contextoValidoEGuardadoComNomeSemEspacos() {
        List<Long> ids = idsDe1Ate(8);
        when(perfis.filtrarInexistentes(ids)).thenReturn(new ArrayList<>());
        when(contextoRepositorio.save(any(ContextoGrupos.class))).thenAnswer(invocacao -> {
            ContextoGrupos contexto = invocacao.getArgument(0);
            contexto.setId(10L);
            return contexto;
        });
        ContextoResposta resposta = criarServico().criarContexto(new CriarContextoPedido("  Trabalho 1  ", ids));
        assertEquals(10L, resposta.id());
        assertEquals("Trabalho 1", resposta.nome());
        assertEquals(8, resposta.estudanteIds().size());
    }

    // ---------------------------------------------------------- gerar grupos

    @Test
    void gerarComContextoInexistenteLancaNaoEncontrado() {
        when(contextoRepositorio.findById(99L)).thenReturn(Optional.empty());
        ServicoGrupos servico = criarServico();
        assertThrows(RecursoNaoEncontradoException.class, () -> servico.gerarGrupos(99L, null));
    }

    @Test
    void gerarComOnzeEstudantesLancaConfiguracaoImpossivel() {
        ContextoGrupos contexto = contextoCom(11);
        when(contextoRepositorio.findById(1L)).thenReturn(Optional.of(contexto));
        when(perfis.obterParaMatching(contexto.getEstudanteIds())).thenReturn(estudantes(11));
        ServicoGrupos servico = criarServico();
        assertThrows(ConfiguracaoImpossivelException.class, () -> servico.gerarGrupos(1L, null));
        verify(geracaoRepositorio, never()).save(any());
    }

    @Test
    void gerarComPesosNegativosLancaIllegalArgument() {
        ContextoGrupos contexto = contextoCom(8);
        when(contextoRepositorio.findById(1L)).thenReturn(Optional.of(contexto));
        ServicoGrupos servico = criarServico();
        GerarGruposPedido pedido = new GerarGruposPedido(new PesosPedido(-1.0, null, null, null), 5L);
        assertThrows(IllegalArgumentException.class, () -> servico.gerarGrupos(1L, pedido));
    }

    @Test
    void gerarVinteETresEstudantesPersisteCincoGrupos() {
        ContextoGrupos contexto = contextoCom(23);
        when(contextoRepositorio.findById(1L)).thenReturn(Optional.of(contexto));
        when(perfis.obterParaMatching(contexto.getEstudanteIds())).thenReturn(estudantes(23));
        when(geracaoRepositorio.save(any(GeracaoGrupos.class))).thenAnswer(invocacao -> {
            GeracaoGrupos geracao = invocacao.getArgument(0);
            geracao.setId(77L);
            return geracao;
        });

        GeracaoResposta resposta = criarServico().gerarGrupos(1L, new GerarGruposPedido(null, 42L));

        assertEquals(77L, resposta.idGeracao());
        assertEquals(42L, resposta.semente());
        assertEquals(5, resposta.grupos().size());
        int total = 0;
        for (GrupoResposta grupo : resposta.grupos()) {
            int tamanho = grupo.membros().size();
            assertTrue(tamanho == 4 || tamanho == 5);
            total = total + tamanho;
        }
        assertEquals(23, total);
        verify(geracaoRepositorio).save(any(GeracaoGrupos.class));
    }
}
