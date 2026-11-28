package pt.studymatch.grupos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Estratégia de matching: score ponderado com regras explícitas.
 *
 * Passo 1: validar (sem duplicados) e calcular os tamanhos (4 ou 5).
 * Passo 2: distribuição inicial em "serpentina" por média (grupos comparáveis).
 * Passo 3: melhoria local por trocas entre grupos enquanto a pontuação global subir.
 *
 * O resultado é determinístico: a mesma semente dá sempre os mesmos grupos.
 */
public class GeradorGrupos {

    private static final int MAXIMO_ITERACOES = 2000;

    private final CalculadoraTamanhosGrupos calculadoraTamanhos = new CalculadoraTamanhosGrupos();
    private final PesosMatching pesos;
    private final long semente;

    public GeradorGrupos(PesosMatching pesos, long semente) {
        this.pesos = pesos;
        this.semente = semente;
    }

    public List<GrupoGerado> gerar(List<EstudanteParaMatching> estudantes) {
        validarSemDuplicados(estudantes);
        int[] tamanhos = calculadoraTamanhos.calcular(estudantes.size());
        double mediaGlobal = calcularMediaGlobal(estudantes);
        List<String> todasCompetencias = listarCompetencias(estudantes);

        List<GrupoGerado> grupos = distribuirEmSerpentina(estudantes, tamanhos);
        melhorarPorTrocas(grupos, mediaGlobal, todasCompetencias);

        for (GrupoGerado grupo : grupos) {
            atualizarIndicadores(grupo, mediaGlobal, todasCompetencias);
        }
        return grupos;
    }

    private void validarSemDuplicados(List<EstudanteParaMatching> estudantes) {
        Set<Long> vistos = new HashSet<>();
        for (EstudanteParaMatching estudante : estudantes) {
            boolean novo = vistos.add(estudante.getId());
            if (!novo) {
                throw new IllegalArgumentException("Estudante duplicado na lista: id " + estudante.getId());
            }
        }
    }

    private double calcularMediaGlobal(List<EstudanteParaMatching> estudantes) {
        double soma = 0.0;
        for (EstudanteParaMatching estudante : estudantes) {
            soma = soma + estudante.getMediaNormalizada();
        }
        return soma / estudantes.size();
    }

    private List<String> listarCompetencias(List<EstudanteParaMatching> estudantes) {
        Set<String> nomes = new HashSet<>();
        for (EstudanteParaMatching estudante : estudantes) {
            nomes.addAll(estudante.getCompetencias().keySet());
        }
        List<String> lista = new ArrayList<>(nomes);
        lista.sort(Comparator.naturalOrder());
        return lista;
    }

    /** Ordena por média (desempate por id) e reparte 0,1,2..n-1,n-1,..2,1,0 pelos grupos. */
    private List<GrupoGerado> distribuirEmSerpentina(List<EstudanteParaMatching> estudantes, int[] tamanhos) {
        List<EstudanteParaMatching> ordenados = new ArrayList<>(estudantes);
        ordenados.sort(Comparator
                .comparingDouble(EstudanteParaMatching::getMediaNormalizada).reversed()
                .thenComparing(EstudanteParaMatching::getId));

        List<GrupoGerado> grupos = new ArrayList<>();
        for (int indice = 0; indice < tamanhos.length; indice = indice + 1) {
            grupos.add(new GrupoGerado(indice + 1));
        }

        int posicao = 0;
        boolean aDescer = false;
        for (EstudanteParaMatching estudante : ordenados) {
            // procurar o próximo grupo (na ordem da serpentina) que ainda tenha lugar
            int tentativas = 0;
            while (grupos.get(posicao).getMembros().size() >= tamanhos[posicao] && tentativas < 2 * tamanhos.length) {
                posicao = proximaPosicao(posicao, tamanhos.length, aDescer);
                if (posicao == 0 || posicao == tamanhos.length - 1) {
                    aDescer = !aDescer;
                }
                tentativas = tentativas + 1;
            }
            grupos.get(posicao).getMembros().add(estudante);

            int seguinte = proximaPosicao(posicao, tamanhos.length, aDescer);
            if (tamanhos.length > 1 && (seguinte < 0 || seguinte >= tamanhos.length)) {
                aDescer = !aDescer;
                seguinte = posicao;
            }
            posicao = seguinte;
        }
        return grupos;
    }

    private int proximaPosicao(int posicao, int total, boolean aDescer) {
        if (aDescer) {
            return posicao - 1;
        }
        return posicao + 1;
    }

    private void melhorarPorTrocas(List<GrupoGerado> grupos, double mediaGlobal, List<String> competencias) {
        Random aleatorio = new Random(semente);
        double melhorGlobal = pontuacaoGlobal(grupos, mediaGlobal, competencias);

        for (int iteracao = 0; iteracao < MAXIMO_ITERACOES; iteracao = iteracao + 1) {
            if (grupos.size() < 2) {
                return;
            }
            int a = aleatorio.nextInt(grupos.size());
            int b = aleatorio.nextInt(grupos.size());
            if (a == b) {
                continue;
            }
            GrupoGerado grupoA = grupos.get(a);
            GrupoGerado grupoB = grupos.get(b);
            int i = aleatorio.nextInt(grupoA.getMembros().size());
            int j = aleatorio.nextInt(grupoB.getMembros().size());

            EstudanteParaMatching estudanteA = grupoA.getMembros().get(i);
            EstudanteParaMatching estudanteB = grupoB.getMembros().get(j);
            grupoA.getMembros().set(i, estudanteB);
            grupoB.getMembros().set(j, estudanteA);

            double novoGlobal = pontuacaoGlobal(grupos, mediaGlobal, competencias);
            if (novoGlobal > melhorGlobal) {
                melhorGlobal = novoGlobal;
            } else {
                // a troca não ajudou: desfazer
                grupoA.getMembros().set(i, estudanteA);
                grupoB.getMembros().set(j, estudanteB);
            }
        }
    }

    private double pontuacaoGlobal(List<GrupoGerado> grupos, double mediaGlobal, List<String> competencias) {
        double soma = 0.0;
        for (GrupoGerado grupo : grupos) {
            soma = soma + pontuacaoDoGrupo(grupo.getMembros(), mediaGlobal, competencias);
        }
        return soma / grupos.size();
    }

    /** Pontuação de um conjunto de membros (0 a 1, aproximadamente). Público para ser testável. */
    public double pontuacaoDoGrupo(List<EstudanteParaMatching> membros, double mediaGlobal, List<String> competencias) {
        double cobertura = calcularCobertura(membros, competencias);
        double media = calcularMedia(membros);
        double equilibrio = 1.0 - Math.min(1.0, Math.abs(media - mediaGlobal));
        int coldStart = contarColdStart(membros);
        double penalizacao = 0.0;
        if (coldStart > 1) {
            penalizacao = (double) (coldStart - 1) / membros.size();
        }
        return pesos.getPesoCobertura() * cobertura
                + pesos.getPesoEquilibrio() * equilibrio
                - pesos.getPesoColdStart() * penalizacao;
    }

    private double calcularCobertura(List<EstudanteParaMatching> membros, List<String> competencias) {
        if (competencias.isEmpty()) {
            return 0.0;
        }
        int cobertas = 0;
        for (String competencia : competencias) {
            boolean coberta = false;
            for (EstudanteParaMatching membro : membros) {
                Double nivel = membro.getCompetencias().get(competencia);
                if (nivel != null && nivel >= pesos.getLimiarCompetencia()) {
                    coberta = true;
                }
            }
            if (coberta) {
                cobertas = cobertas + 1;
            }
        }
        return (double) cobertas / competencias.size();
    }

    private double calcularMedia(List<EstudanteParaMatching> membros) {
        double soma = 0.0;
        for (EstudanteParaMatching membro : membros) {
            soma = soma + membro.getMediaNormalizada();
        }
        return soma / membros.size();
    }

    private int contarColdStart(List<EstudanteParaMatching> membros) {
        int total = 0;
        for (EstudanteParaMatching membro : membros) {
            if (membro.isColdStart()) {
                total = total + 1;
            }
        }
        return total;
    }

    private void atualizarIndicadores(GrupoGerado grupo, double mediaGlobal, List<String> competencias) {
        double pontuacao = pontuacaoDoGrupo(grupo.getMembros(), mediaGlobal, competencias);
        grupo.definirIndicadores(pontuacao, calcularMedia(grupo.getMembros()),
                calcularCobertura(grupo.getMembros(), competencias), contarColdStart(grupo.getMembros()));
    }
}
