package pt.studymatch.grupos.api;

import java.time.LocalDateTime;
import java.util.List;

public record ContextoResposta(Long id, String nome, LocalDateTime dataCriacao, List<Long> estudanteIds) {
}
