package pt.studymatch.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
 * Dados de demonstração para a formação de grupos (Sprint 3).
 *
 * Só corre com o perfil "demo", por exemplo:
 *   ./mvnw spring-boot:run -Dspring-boot.run.profiles=h2file,demo
 *
 * Cria 23 estudantes (números 90001 a 90023):
 *  - 18 com notas em 3 a 5 UCs (perfil académico);
 *  - 5 em cold start, só com auto-declaração.
 * 23 estudantes dão a distribuição 5 + 5 + 5 + 4 + 4 do enunciado.
 * Corre depois dos DadosIniciais (evento ApplicationReadyEvent) e não duplica nada se já existirem.
 */
@Component
@Profile("demo")
public class DadosDemonstracao {

    private static final String PRIMEIRO_NUMERO = "90001";
    private static final String ANO_LETIVO = "2025/2026";
    private static final int ESTUDANTES_COLD_START = 5;

    private static final List<String> NOMES = List.of(
            "Ana Martins", "Bruno Sousa", "Carla Pinto", "Daniel Lopes", "Eva Carvalho",
            "Filipe Rocha", "Gabriela Nunes", "Hugo Teixeira", "Inês Moreira", "João Fernandes",
            "Leonor Gomes", "Marco Ribeiro", "Nádia Correia", "Óscar Mendes", "Patrícia Almeida",
            "Rafael Costa", "Sara Oliveira", "Tiago Cardoso", "Úrsula Freitas", "Vasco Monteiro",
            "Beatriz Lima", "Duarte Ramos", "Marta Vieira");

    private final EstudanteRepository estudanteRepository;
    private final InscricaoRepository inscricaoRepository;
    private final UnidadeCurricularRepository unidadeCurricularRepository;
    private final CompetenciaRepository competenciaRepository;
    private final AutoDeclaracaoRepository autoDeclaracaoRepository;

    public DadosDemonstracao(EstudanteRepository estudanteRepository,
                             InscricaoRepository inscricaoRepository,
                             UnidadeCurricularRepository unidadeCurricularRepository,
                             CompetenciaRepository competenciaRepository,
                             AutoDeclaracaoRepository autoDeclaracaoRepository) {
        this.estudanteRepository = estudanteRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.unidadeCurricularRepository = unidadeCurricularRepository;
        this.competenciaRepository = competenciaRepository;
        this.autoDeclaracaoRepository = autoDeclaracaoRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void criarDados() {
        if (estudanteRepository.existsByNumeroAluno(PRIMEIRO_NUMERO)) {
            return;
        }
        List<UnidadeCurricular> ucs = unidadeCurricularRepository.findAllByOrderByNomeAsc();
        List<Competencia> competencias = competenciaRepository.findAllByOrderByIdAsc();
        Random aleatorio = new Random(2026); // semente fixa: os dados são sempre os mesmos

        int numeroComNotas = NOMES.size() - ESTUDANTES_COLD_START;
        for (int i = 0; i < NOMES.size(); i++) {
            String numero = String.valueOf(90001 + i);
            int ano = 2 + aleatorio.nextInt(2);
            Estudante estudante = estudanteRepository.save(
                    new Estudante(numero, NOMES.get(i), "Engenharia Informática", ano));

            if (i < numeroComNotas) {
                List<UnidadeCurricular> baralhadas = new ArrayList<>(ucs);
                Collections.shuffle(baralhadas, aleatorio);
                int quantasUcs = 3 + aleatorio.nextInt(3); // 3 a 5 UCs, diferentes de estudante para estudante
                for (int u = 0; u < quantasUcs && u < baralhadas.size(); u++) {
                    double nota = 8 + aleatorio.nextInt(13); // 8 a 20
                    inscricaoRepository.save(new Inscricao(estudante, baralhadas.get(u), ANO_LETIVO, nota));
                }
            } else {
                for (Competencia competencia : competencias) {
                    int nivel = 1 + aleatorio.nextInt(5); // 1 a 5
                    autoDeclaracaoRepository.save(new AutoDeclaracao(estudante, competencia, nivel));
                }
            }
        }
    }
}
