package pt.studymatch.grupos.api;

/** Corpo (opcional) do POST /api/contextos-grupos/{id}/geracoes */
public record GerarGruposPedido(PesosPedido pesos, Long semente) {
}
