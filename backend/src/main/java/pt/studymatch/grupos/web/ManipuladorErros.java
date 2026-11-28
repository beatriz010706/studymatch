package pt.studymatch.grupos.web;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pt.studymatch.grupos.ConfiguracaoImpossivelException;
import pt.studymatch.grupos.api.ErroResposta;
import pt.studymatch.grupos.servico.PedidoInvalidoException;
import pt.studymatch.grupos.servico.RecursoNaoEncontradoException;

/**
 * Traduz exceções em respostas HTTP claras. Nunca devolve stack traces nem detalhes internos.
 * Só atua nos controladores do módulo de grupos.
 */
@RestControllerAdvice(basePackageClasses = ControladorGrupos.class)
public class ManipuladorErros {

    @ExceptionHandler({PedidoInvalidoException.class, IllegalArgumentException.class})
    public ResponseEntity<ErroResposta> pedidoInvalido(RuntimeException excecao) {
        return resposta(HttpStatus.BAD_REQUEST, excecao.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> corpoMalformado(HttpMessageNotReadableException excecao) {
        return resposta(HttpStatus.BAD_REQUEST, "Corpo do pedido malformado ou com tipos inválidos.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> identificadorInvalido(MethodArgumentTypeMismatchException excecao) {
        return resposta(HttpStatus.BAD_REQUEST, "Identificador inválido no endereço do pedido.");
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> naoEncontrado(RecursoNaoEncontradoException excecao) {
        return resposta(HttpStatus.NOT_FOUND, excecao.getMessage());
    }

    @ExceptionHandler(ConfiguracaoImpossivelException.class)
    public ResponseEntity<ErroResposta> configuracaoImpossivel(ConfiguracaoImpossivelException excecao) {
        return resposta(HttpStatus.UNPROCESSABLE_ENTITY, excecao.getMessage());
    }

    private ResponseEntity<ErroResposta> resposta(HttpStatus estado, String mensagem) {
        ErroResposta corpo = new ErroResposta(estado.value(), estado.getReasonPhrase(), mensagem, LocalDateTime.now());
        return ResponseEntity.status(estado).body(corpo);
    }
}
