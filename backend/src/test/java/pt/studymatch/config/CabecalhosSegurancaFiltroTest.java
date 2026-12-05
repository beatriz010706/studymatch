package pt.studymatch.config;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Test;

/**
 * Verifica que todas as respostas levam os cabeçalhos de segurança
 * e que o pedido continua a ser processado normalmente.
 */
class CabecalhosSegurancaFiltroTest {

    @Test
    void acrescentaCabecalhosDeSegurancaEContinuaOPedido() throws Exception {
        HttpServletRequest pedido = mock(HttpServletRequest.class);
        HttpServletResponse resposta = mock(HttpServletResponse.class);
        FilterChain cadeia = mock(FilterChain.class);

        new CabecalhosSegurancaFiltro().doFilterInternal(pedido, resposta, cadeia);

        verify(resposta).setHeader("X-Content-Type-Options", "nosniff");
        verify(resposta).setHeader("X-Frame-Options", "DENY");
        verify(resposta).setHeader("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
        verify(resposta).setHeader("Cache-Control", "no-store");
        verify(resposta).setHeader("Referrer-Policy", "no-referrer");
        verify(cadeia).doFilter(pedido, resposta);
    }
}
