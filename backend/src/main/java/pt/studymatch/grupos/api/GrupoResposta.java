package pt.studymatch.grupos.api;

import java.util.List;

public record GrupoResposta(int numero, List<MembroResposta> membros, double pontuacao,
                            double mediaDoGrupo, double cobertura, int numeroColdStart, String explicacao) {
}
