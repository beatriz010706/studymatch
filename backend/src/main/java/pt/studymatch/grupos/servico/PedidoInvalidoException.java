package pt.studymatch.grupos.servico;

/** Dados do pedido inválidos (resulta em HTTP 400). */
public class PedidoInvalidoException extends RuntimeException {
    public PedidoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
