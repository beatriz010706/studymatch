package pt.studymatch.grupos.servico;

/**
 * Dados do pedido de grupos inválidos.
 * Estende IllegalArgumentException para ser tratada (HTTP 400) pelo ApiExceptionHandler,
 * tal como as restantes regras de domínio.
 */
public class PedidoInvalidoException extends IllegalArgumentException {
    public PedidoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
