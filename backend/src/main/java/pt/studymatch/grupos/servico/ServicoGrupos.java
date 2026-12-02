package pt.studymatch.grupos.servico;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.studymatch.grupos.EstudanteParaMatching;
import pt.studymatch.grupos.GeradorGrupos;
import pt.studymatch.grupos.GrupoGerado;
import pt.studymatch.grupos.PesosMatching;
import pt.studymatch.grupos.api.ContextoResposta;
import pt.studymatch.grupos.api.CriarContextoPedido;
import pt.studymatch.grupos.api.GeracaoResposta;
import pt.studymatch.grupos.api.GeracaoResumo;
import pt.studymatch.grupos.api.GerarGruposPedido;
import pt.studymatch.grupos.api.GrupoResposta;
import pt.studymatch.grupos.api.MembroResposta;
import pt.studymatch.grupos.api.PesosPedido;
import pt.studymatch.grupos.perfis.PerfilEstudanteProvider;
import pt.studymatch.grupos.persistencia.ContextoGrupos;
import pt.studymatch.grupos.persistencia.ContextoGruposRepositorio;
import pt.studymatch.grupos.persistencia.GeracaoGrupos;
import pt.studymatch.grupos.persistencia.GeracaoGruposRepositorio;
import pt.studymatch.grupos.persistencia.GrupoPersistido;
import pt.studymatch.grupos.persistencia.MembroGrupo;
import pt.studymatch.service.RecursoNaoEncontradoException;

@Service
public class ServicoGrupos {

    private static final int TAMANHO_MAXIMO_NOME = 120;

    private final ContextoGruposRepositorio contextoRepositorio;
    private final GeracaoGruposRepositorio geracaoRepositorio;
    private final PerfilEstudanteProvider perfis;

    public ServicoGrupos(ContextoGruposRepositorio contextoRepositorio,
                         GeracaoGruposRepositorio geracaoRepositorio,
                         PerfilEstudanteProvider perfis) {
        this.contextoRepositorio = contextoRepositorio;
        this.geracaoRepositorio = geracaoRepositorio;
        this.perfis = perfis;
    }

    // ------------------------------------------------------------ contexto

    @Transactional
    public ContextoResposta criarContexto(CriarContextoPedido pedido) {
        if (pedido == null) {
            throw new PedidoInvalidoException("O pedido não pode estar vazio.");
        }
        String nome = validarNome(pedido.nome());
        List<Long> ids = validarIds(pedido.estudanteIds());

        List<Long> inexistentes = perfis.filtrarInexistentes(ids);
        if (inexistentes != null && !inexistentes.isEmpty()) {
            throw new PedidoInvalidoException("Estudantes inexistentes: " + inexistentes);
        }

        ContextoGrupos contexto = new ContextoGrupos();
        contexto.setNome(nome);
        contexto.setDataCriacao(LocalDateTime.now());
        contexto.setEstudanteIds(new ArrayList<>(ids));
        ContextoGrupos guardado = contextoRepositorio.save(contexto);
        return paraContextoResposta(guardado);
    }

    @Transactional(readOnly = true)
    public ContextoResposta obterContexto(Long id) {
        return paraContextoResposta(procurarContexto(id));
    }

    private String validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new PedidoInvalidoException("O nome do contexto é obrigatório.");
        }
        String limpo = nome.trim();
        if (limpo.length() > TAMANHO_MAXIMO_NOME) {
            throw new PedidoInvalidoException("O nome do contexto não pode ter mais de " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
        return limpo;
    }

    private List<Long> validarIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new PedidoInvalidoException("É necessário indicar pelo menos um estudante elegível.");
        }
        Set<Long> vistos = new HashSet<>();
        for (Long id : ids) {
            if (id == null || id <= 0) {
                throw new PedidoInvalidoException("Identificador de estudante inválido: " + id);
            }
            boolean novo = vistos.add(id);
            if (!novo) {
                throw new PedidoInvalidoException("Estudante repetido na lista: " + id);
            }
        }
        return ids;
    }

    private ContextoGrupos procurarContexto(Long id) {
        return contextoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contexto não encontrado: " + id));
    }

    // ------------------------------------------------------------ geração

    @Transactional
    public GeracaoResposta gerarGrupos(Long contextoId, GerarGruposPedido pedido) {
        ContextoGrupos contexto = procurarContexto(contextoId);

        PesosMatching pesos = construirPesos(pedido == null ? null : pedido.pesos());
        long semente;
        if (pedido != null && pedido.semente() != null) {
            semente = pedido.semente();
        } else {
            semente = System.nanoTime();
        }

        List<EstudanteParaMatching> estudantes = perfis.obterParaMatching(contexto.getEstudanteIds());
        // Pode lançar ConfiguracaoImpossivelException (resulta em HTTP 422)
        List<GrupoGerado> gerados = new GeradorGrupos(pesos, semente).gerar(estudantes);

        GeracaoGrupos geracao = new GeracaoGrupos();
        geracao.setContexto(contexto);
        geracao.setDataGeracao(LocalDateTime.now());
        geracao.setSemente(semente);
        geracao.setPesoCobertura(pesos.getPesoCobertura());
        geracao.setPesoEquilibrio(pesos.getPesoEquilibrio());
        geracao.setPesoColdStart(pesos.getPesoColdStart());
        geracao.setLimiarCompetencia(pesos.getLimiarCompetencia());

        double somaPontuacoes = 0.0;
        for (GrupoGerado gerado : gerados) {
            geracao.getGrupos().add(paraGrupoPersistido(gerado, geracao));
            somaPontuacoes = somaPontuacoes + gerado.getPontuacao();
        }
        geracao.setPontuacaoGlobal(somaPontuacoes / gerados.size());

        GeracaoGrupos guardada = geracaoRepositorio.save(geracao);
        return paraGeracaoResposta(guardada);
    }

    @Transactional(readOnly = true)
    public List<GeracaoResumo> listarGeracoes(Long contextoId) {
        procurarContexto(contextoId);
        List<GeracaoResumo> resumos = new ArrayList<>();
        for (GeracaoGrupos geracao : geracaoRepositorio.findByContextoIdOrderByDataGeracaoDesc(contextoId)) {
            resumos.add(new GeracaoResumo(geracao.getId(), geracao.getDataGeracao(),
                    geracao.getGrupos().size(), geracao.getPontuacaoGlobal()));
        }
        return resumos;
    }

    @Transactional(readOnly = true)
    public GeracaoResposta obterGeracao(Long idGeracao) {
        GeracaoGrupos geracao = geracaoRepositorio.findById(idGeracao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Geração não encontrada: " + idGeracao));
        return paraGeracaoResposta(geracao);
    }

    // ------------------------------------------------------------ conversões

    private PesosMatching construirPesos(PesosPedido pedido) {
        PesosMatching padrao = PesosMatching.padrao();
        if (pedido == null) {
            return padrao;
        }
        double cobertura = valorOuPadrao(pedido.pesoCobertura(), padrao.getPesoCobertura());
        double equilibrio = valorOuPadrao(pedido.pesoEquilibrio(), padrao.getPesoEquilibrio());
        double coldStart = valorOuPadrao(pedido.pesoColdStart(), padrao.getPesoColdStart());
        double limiar = valorOuPadrao(pedido.limiarCompetencia(), padrao.getLimiarCompetencia());
        if (limiar < 0.0 || limiar > 1.0) {
            throw new IllegalArgumentException("O limiar de competência tem de estar entre 0 e 1.");
        }
        // PesosMatching rejeita pesos negativos com IllegalArgumentException (HTTP 400)
        return new PesosMatching(cobertura, equilibrio, coldStart, limiar);
    }

    private double valorOuPadrao(Double valor, double padrao) {
        if (valor == null) {
            return padrao;
        }
        return valor;
    }

    private GrupoPersistido paraGrupoPersistido(GrupoGerado gerado, GeracaoGrupos geracao) {
        GrupoPersistido grupo = new GrupoPersistido();
        grupo.setGeracao(geracao);
        grupo.setNumero(gerado.getNumero());
        grupo.setPontuacao(gerado.getPontuacao());
        grupo.setMediaDoGrupo(gerado.getMediaDoGrupo());
        grupo.setCobertura(gerado.getCoberturaCompetencias());
        grupo.setNumeroColdStart(gerado.getNumeroColdStart());
        grupo.setExplicacao(gerado.explicar());
        for (EstudanteParaMatching estudante : gerado.getMembros()) {
            grupo.getMembros().add(new MembroGrupo(estudante.getId(), estudante.getNome(),
                    estudante.getMediaNormalizada(), estudante.isColdStart(),
                    textoCompetencias(estudante.getCompetencias())));
        }
        return grupo;
    }

    private String textoCompetencias(Map<String, Double> competencias) {
        // TreeMap para a ordem ser sempre a mesma
        Map<String, Double> ordenadas = new TreeMap<>(competencias);
        StringBuilder texto = new StringBuilder();
        for (Map.Entry<String, Double> entrada : ordenadas.entrySet()) {
            if (texto.length() > 0) {
                texto.append(", ");
            }
            texto.append(entrada.getKey()).append(" (").append(String.format("%.2f", entrada.getValue())).append(")");
        }
        String resultado = texto.toString();
        if (resultado.length() > 500) {
            resultado = resultado.substring(0, 500);
        }
        return resultado;
    }

    private ContextoResposta paraContextoResposta(ContextoGrupos contexto) {
        return new ContextoResposta(contexto.getId(), contexto.getNome(), contexto.getDataCriacao(),
                new ArrayList<>(contexto.getEstudanteIds()));
    }

    private GeracaoResposta paraGeracaoResposta(GeracaoGrupos geracao) {
        List<GrupoResposta> grupos = new ArrayList<>();
        for (GrupoPersistido grupo : geracao.getGrupos()) {
            List<MembroResposta> membros = new ArrayList<>();
            for (MembroGrupo membro : grupo.getMembros()) {
                membros.add(new MembroResposta(membro.getEstudanteId(), membro.getNome(),
                        membro.getMediaNormalizada(), membro.isColdStart(), membro.getCompetencias()));
            }
            grupos.add(new GrupoResposta(grupo.getNumero(), membros, grupo.getPontuacao(),
                    grupo.getMediaDoGrupo(), grupo.getCobertura(), grupo.getNumeroColdStart(), grupo.getExplicacao()));
        }
        return new GeracaoResposta(geracao.getId(), geracao.getContexto().getId(), geracao.getDataGeracao(),
                geracao.getSemente(), geracao.getPontuacaoGlobal(), grupos);
    }
}
