package pt.studymatch.grupos.api;

import java.util.List;

/** Corpo do POST /api/contextos-grupos */
public record CriarContextoPedido(String nome, List<Long> estudanteIds) {
}
