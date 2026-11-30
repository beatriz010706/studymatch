package pt.studymatch.grupos;

import java.util.Map;

/**
 * Vista simplificada de um estudante para o algoritmo de grupos.
 * Constrói-se a partir do perfil do Sprint 2 no AdaptadorPerfisSprint2.
 * Se o estudante estiver em cold start (pouco histórico académico), a média e as competências
 * vêm sobretudo do questionário de auto-declaração (estratégia de cold start do Sprint 2).
 */
public class EstudanteParaMatching {

    private final Long id;
    private final String nome;
    private final double mediaNormalizada;            // 0.0 a 1.0
    private final Map<String, Double> competencias;   // nome -> nível 0.0 a 1.0
    private final boolean coldStart;

    public EstudanteParaMatching(Long id, String nome, double mediaNormalizada,
                                 Map<String, Double> competencias, boolean coldStart) {
        this.id = id;
        this.nome = nome;
        this.mediaNormalizada = mediaNormalizada;
        this.competencias = competencias;
        this.coldStart = coldStart;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public double getMediaNormalizada() { return mediaNormalizada; }
    public Map<String, Double> getCompetencias() { return competencias; }
    public boolean isColdStart() { return coldStart; }
}
