package pt.studymatch.grupos.servico;

/** Contexto ou geração inexistente (resulta em HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
