package pt.studymatch.grupos.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import pt.studymatch.controller.ApiExceptionHandler;
import pt.studymatch.grupos.ConfiguracaoImpossivelException;
import pt.studymatch.grupos.api.ContextoResposta;
import pt.studymatch.grupos.servico.PedidoInvalidoException;
import pt.studymatch.grupos.servico.ServicoGrupos;
import pt.studymatch.service.RecursoNaoEncontradoException;

/**
 * Verifica a tradução de exceções em códigos HTTP depois de unificar o tratamento de erros:
 * toda a API responde com { "erro": "mensagem" }.
 */
@ExtendWith(MockitoExtension.class)
class ControladorGruposTest {

    @Mock
    private ServicoGrupos servico;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.standaloneSetup(new ControladorGrupos(servico))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void criarContextoValidoDevolve201() throws Exception {
        when(servico.criarContexto(any()))
                .thenReturn(new ContextoResposta(1L, "Turma A", null, List.of(1L, 2L, 3L, 4L)));

        mvc.perform(post("/api/contextos-grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Turma A\",\"estudanteIds\":[1,2,3,4]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void pedidoInvalidoDevolve400ComMensagem() throws Exception {
        when(servico.criarContexto(any()))
                .thenThrow(new PedidoInvalidoException("O nome do contexto é obrigatório."));

        mvc.perform(post("/api/contextos-grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"estudanteIds\":[1]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("O nome do contexto é obrigatório."));
    }

    @Test
    void configuracaoImpossivelDevolve422() throws Exception {
        when(servico.gerarGrupos(eq(5L), any()))
                .thenThrow(new ConfiguracaoImpossivelException(6, "Não existe distribuição válida para 6 estudantes."));

        mvc.perform(post("/api/contextos-grupos/5/geracoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void geracaoInexistenteDevolve404() throws Exception {
        when(servico.obterGeracao(99L)).thenThrow(new RecursoNaoEncontradoException("Geração não encontrada: 99"));

        mvc.perform(get("/api/geracoes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Geração não encontrada: 99"));
    }

    @Test
    void identificadorNaoNumericoDevolve400() throws Exception {
        mvc.perform(get("/api/geracoes/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Identificador inválido no endereço do pedido."));
    }

    @Test
    void jsonMalformadoDevolve400() throws Exception {
        mvc.perform(post("/api/contextos-grupos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }
}
