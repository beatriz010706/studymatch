package pt.studymatch.grupos;

import java.util.ArrayList;
import java.util.List;

/** Um grupo gerado, com os indicadores que explicam porque foi formado assim. */
public class GrupoGerado {

    private final int numero;
    private final List<EstudanteParaMatching> membros = new ArrayList<>();
    private double pontuacao;
    private double mediaDoGrupo;
    private double coberturaCompetencias;   // 0.0 a 1.0
    private int numeroColdStart;

    public GrupoGerado(int numero) {
        this.numero = numero;
    }

    public int getNumero() { return numero; }
    public List<EstudanteParaMatching> getMembros() { return membros; }
    public double getPontuacao() { return pontuacao; }
    public double getMediaDoGrupo() { return mediaDoGrupo; }
    public double getCoberturaCompetencias() { return coberturaCompetencias; }
    public int getNumeroColdStart() { return numeroColdStart; }

    public void definirIndicadores(double pontuacao, double mediaDoGrupo, double cobertura, int numeroColdStart) {
        this.pontuacao = pontuacao;
        this.mediaDoGrupo = mediaDoGrupo;
        this.coberturaCompetencias = cobertura;
        this.numeroColdStart = numeroColdStart;
    }

    /** Texto curto para mostrar no ecrã (requisito 4: explicar porque ficaram juntos). */
    public String explicar() {
        return "Grupo " + numero + ": cobertura de competências "
                + Math.round(coberturaCompetencias * 100) + "%, média "
                + String.format("%.2f", mediaDoGrupo) + ", cold start: " + numeroColdStart
                + ", pontuação " + String.format("%.3f", pontuacao);
    }
}
