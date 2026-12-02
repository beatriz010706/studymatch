package pt.studymatch.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import pt.studymatch.grupos.ConfiguracaoImpossivelException;
import pt.studymatch.service.InscricaoDuplicadaException;
import pt.studymatch.service.NumeroAlunoDuplicadoException;
import pt.studymatch.service.RecursoNaoEncontradoException;

/**
 * Único ponto de tradução de exceções em respostas HTTP, para toda a API
 * (Sprint 2 e formação de grupos). O corpo é sempre { "erro": "mensagem" }
 * e nunca inclui stack traces nem detalhes internos.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NumeroAlunoDuplicadoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarNumeroDuplicado(NumeroAlunoDuplicadoException excecao) {
        return Map.of("erro", excecao.getMessage());
    }

    @ExceptionHandler(InscricaoDuplicadaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> tratarInscricaoDuplicada(InscricaoDuplicadaException excecao) {
        return Map.of("erro", excecao.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> tratarNaoEncontrado(RecursoNaoEncontradoException excecao) {
        return Map.of("erro", excecao.getMessage());
    }

    // Regras de domínio violadas (ex.: nota fora de 0-20, nível fora de 1-5, pedido de grupos inválido)
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarPedidoInvalido(IllegalArgumentException excecao) {
        return Map.of("erro", excecao.getMessage());
    }

    // Erros das anotações @Valid (campos obrigatórios, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarValidacao(MethodArgumentNotValidException excecao) {
        String mensagem = excecao.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .findFirst()
                .orElse("Pedido inválido");
        return Map.of("erro", mensagem);
    }

    // JSON malformado ou com tipos errados (ex.: "anoCurricular": "dois")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarCorpoMalformado(HttpMessageNotReadableException excecao) {
        return Map.of("erro", "Corpo do pedido malformado ou com tipos inválidos.");
    }

    // Identificador inválido no endereço (ex.: /api/estudantes/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> tratarIdentificadorInvalido(MethodArgumentTypeMismatchException excecao) {
        return Map.of("erro", "Identificador inválido no endereço do pedido.");
    }

    // Número de estudantes sem distribuição válida em grupos de 4 ou 5 (ex.: 6, 7, 11)
    @ExceptionHandler(ConfiguracaoImpossivelException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Map<String, String> tratarConfiguracaoImpossivel(ConfiguracaoImpossivelException excecao) {
        return Map.of("erro", excecao.getMessage());
    }
}
