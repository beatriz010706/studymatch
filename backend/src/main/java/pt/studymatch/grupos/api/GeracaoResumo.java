package pt.studymatch.grupos.api;

import java.time.LocalDateTime;

public record GeracaoResumo(Long idGeracao, LocalDateTime dataGeracao, int numeroGrupos, double pontuacaoGlobal) {
}
