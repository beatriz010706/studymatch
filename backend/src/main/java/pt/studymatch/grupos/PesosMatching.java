package pt.studymatch.grupos;

/**
 * Pesos configuráveis do score ponderado (extensão da equipa: critérios configuráveis).
 *
 * Os três pesos (cobertura, equilíbrio e cold start) são normalizados para somarem 1,
 * mantendo a proporção escolhida pelo utilizador. Por exemplo, 1 / 1 / 1 passa a 1/3 / 1/3 / 1/3.
 * Assim a pontuação de um grupo fica sempre entre 0 e 1, sejam quais forem os valores escolhidos no ecrã.
 */
public class PesosMatching {

    private final double pesoCobertura;        // competências diferentes cobertas pelo grupo
    private final double pesoEquilibrio;       // média do grupo próxima da média global
    private final double pesoColdStart;        // penalização por vários cold start no mesmo grupo
    private final double limiarCompetencia;    // nível a partir do qual um estudante "tem" a competência

    public PesosMatching(double pesoCobertura, double pesoEquilibrio, double pesoColdStart, double limiarCompetencia) {
        if (pesoCobertura < 0 || pesoEquilibrio < 0 || pesoColdStart < 0) {
            throw new IllegalArgumentException("Os pesos não podem ser negativos.");
        }
        double soma = pesoCobertura + pesoEquilibrio + pesoColdStart;
        if (soma == 0) {
            throw new IllegalArgumentException("Pelo menos um dos pesos tem de ser maior do que 0.");
        }
        this.pesoCobertura = pesoCobertura / soma;
        this.pesoEquilibrio = pesoEquilibrio / soma;
        this.pesoColdStart = pesoColdStart / soma;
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
