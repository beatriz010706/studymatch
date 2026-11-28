package pt.studymatch.grupos.perfis;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import pt.studymatch.dto.CompetenciaPerfilResponse;
import pt.studymatch.dto.PerfilResponse;
import pt.studymatch.grupos.EstudanteParaMatching;
import pt.studymatch.grupos.servico.PedidoInvalidoException;
import pt.studymatch.model.Estudante;
import pt.studymatch.model.Inscricao;
import pt.studymatch.repository.EstudanteRepository;
import pt.studymatch.repository.InscricaoRepository;
import pt.studymatch.service.PerfilService;

/**
 * Liga o módulo de grupos ao código do Sprint 2.
 *
 * Para cada estudante usa o mesmo perfil que o endpoint GET /api/estudantes/{id}/perfil devolve,
 * por isso a estratégia de cold start do Sprint 2 (auto-declaração + notas) já vem aplicada.
 *
 * Conversões para o algoritmo de grupos (tudo na escala 0 a 1):
 *  - média: média das notas lançadas / 20;
 *    sem notas (cold start puro), usa a média dos níveis estimados das competências / 100;
 *    sem notas nem auto-declaração, usa o valor neutro 0,5;
 *  - competências: nível do perfil (0 a 100) / 100; as competências desconhecidas não entram;
 *  - cold start: maturidade do perfil abaixo de {@link #LIMIAR_MATURIDADE_COLD_START}
 *    (na prática, estudantes com notas em menos de 3 UCs).
 */
@Component
public class AdaptadorPerfisSprint2 implements PerfilEstudanteProvider {

    public static final double NOTA_MAXIMA = 20.0;
    public static final double NIVEL_MAXIMO = 100.0;
    public static final double MEDIA_NEUTRA = 0.5;
    public static final double LIMIAR_MATURIDADE_COLD_START = 0.2;

    private final EstudanteRepository estudanteRepository;
    private final InscricaoRepository inscricaoRepository;
    private final PerfilService perfilService;

    public AdaptadorPerfisSprint2(EstudanteRepository estudanteRepository,
                                  InscricaoRepository inscricaoRepository,
                                  PerfilService perfilService) {
        this.estudanteRepository = estudanteRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.perfilService = perfilService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> filtrarInexistentes(List<Long> ids) {
        Set<Long> existentes = new HashSet<>();
        for (Estudante estudante : estudanteRepository.findAllById(ids)) {
            existentes.add(estudante.getId());
        }
        List<Long> inexistentes = new ArrayList<>();
        for (Long id : ids) {
            if (!existentes.contains(id)) {
                inexistentes.add(id);
            }
        }
        return inexistentes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudanteParaMatching> obterParaMatching(List<Long> ids) {
        Map<Long, Estudante> porId = new HashMap<>();
        for (Estudante estudante : estudanteRepository.findAllById(ids)) {
            porId.put(estudante.getId(), estudante);
        }

        List<EstudanteParaMatching> resultado = new ArrayList<>();
        for (Long id : ids) {
            Estudante estudante = porId.get(id);
            if (estudante == null) {
                throw new PedidoInvalidoException("O estudante " + id + " já não existe.");
            }
            List<Double> notas = notasLancadas(inscricaoRepository.findByEstudanteId(id));
            PerfilResponse perfil = perfilService.obterPerfil(id);
            resultado.add(converter(id, estudante.getNome(), notas, perfil));
        }
        return resultado;
    }

    /**
     * Conversão pura (sem base de dados), testada em AdaptadorPerfisSprint2Test.
     */
    static EstudanteParaMatching converter(Long id, String nome, List<Double> notas, PerfilResponse perfil) {
        Map<String, Double> competencias = new HashMap<>();
        for (CompetenciaPerfilResponse competencia : perfil.competencias()) {
            if (competencia.nivel() != null) {
                competencias.put(competencia.codigo(), limitar(competencia.nivel() / NIVEL_MAXIMO));
            }
        }

        double media;
        if (!notas.isEmpty()) {
            media = limitar(mediaDe(notas) / NOTA_MAXIMA);
        } else if (!competencias.isEmpty()) {
            media = mediaDe(new ArrayList<>(competencias.values()));
        } else {
            media = MEDIA_NEUTRA;
        }

        boolean coldStart = perfil.maturidade() < LIMIAR_MATURIDADE_COLD_START;
        return new EstudanteParaMatching(id, nome, media, competencias, coldStart);
    }

    private static List<Double> notasLancadas(List<Inscricao> inscricoes) {
        List<Double> notas = new ArrayList<>();
        for (Inscricao inscricao : inscricoes) {
            if (inscricao.getNota() != null) {
                notas.add(inscricao.getNota());
            }
        }
        return notas;
    }

    private static double mediaDe(List<Double> valores) {
        double soma = 0;
        for (Double valor : valores) {
            soma = soma + valor;
        }
        return soma / valores.size();
    }

    private static double limitar(double valor) {
        return Math.max(0.0, Math.min(1.0, valor));
    }
}
