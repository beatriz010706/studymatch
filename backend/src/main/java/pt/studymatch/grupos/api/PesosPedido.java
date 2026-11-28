package pt.studymatch.grupos.api;

/** Todos os campos são opcionais; o que faltar usa o valor padrão. */
public record PesosPedido(Double pesoCobertura, Double pesoEquilibrio, Double pesoColdStart, Double limiarCompetencia) {
}
