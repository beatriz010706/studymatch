package pt.studymatch.grupos;

/** Pesos configuráveis do score ponderado (extensão da equipa: critérios configuráveis). */
public class PesosMatching {

    private final double pesoCobertura;        // competências diferentes cobertas pelo grupo
    private final double pesoEquilibrio;       // média do grupo próxima da média global
    private final double pesoColdStart;        // penalização por vários cold start no mesmo grupo
    private final double limiarCompetencia;    // nível a partir do qual um estudante "tem" a competência

    public PesosMatching(double pesoCobertura, double pesoEquilibrio, double pesoColdStart, double limiarCompetencia) {
        if (pesoCobertura < 0 || pesoEquilibrio < 0 || pesoColdStart < 0) {
            throw new IllegalArgumentException("Os pesos não podem ser negativos.");
        }
        this.pesoCobertura = pesoCobertura;
        this.pesoEquilibrio = pesoEquilibrio;
        this.pesoColdStart = pesoColdStart;
        this.limiarCompetencia = limiarCompetencia;
    }

    public static PesosMatching padrao() {
        return new PesosMatching(0.5, 0.3, 0.2, 0.6);
    }

    public double getPesoCobertura() { return pesoCobertura; }
    public double getPesoEquilibrio() { return pesoEquilibrio; }
    public double getPesoColdStart() { return pesoColdStart; }
    public double getLimiarCompetencia() { return limiarCompetencia; }
}
