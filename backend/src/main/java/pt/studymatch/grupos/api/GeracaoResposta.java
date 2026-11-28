package pt.studymatch.grupos.api;

import java.time.LocalDateTime;
import java.util.List;

public record GeracaoResposta(Long idGeracao, Long contextoId, LocalDateTime dataGeracao, Long semente,
                              double pontuacaoGlobal, List<GrupoResposta> grupos) {
}
