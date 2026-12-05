package pt.studymatch.config;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Acrescenta cabeçalhos de segurança a todas as respostas da API.
 * Corrige os alertas do OWASP ZAP sobre cabeçalhos em falta
 * (X-Content-Type-Options, anti-clickjacking, CSP e cache de dados pessoais).
 */
@Component
public class CabecalhosSegurancaFiltro extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        // O browser não pode "adivinhar" o tipo do conteúdo (evita interpretar JSON como HTML/script)
        resposta.setHeader("X-Content-Type-Options", "nosniff");
        // A API não deve ser mostrada dentro de frames de outros sites (clickjacking)
        resposta.setHeader("X-Frame-Options", "DENY");
        // A API só devolve JSON: não precisa de carregar scripts, imagens nem frames
        resposta.setHeader("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
        // Dados de estudantes não devem ficar guardados em caches intermédias
        resposta.setHeader("Cache-Control", "no-store");
        resposta.setHeader("Referrer-Policy", "no-referrer");
        cadeia.doFilter(pedido, resposta);
    }
}
