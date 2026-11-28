package pt.studymatch.grupos.api;

import java.time.LocalDateTime;

public record ErroResposta(int estado, String erro, String mensagem, LocalDateTime momento) {
}
