package pt.studymatch.grupos.web;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.studymatch.grupos.api.ContextoResposta;
import pt.studymatch.grupos.api.CriarContextoPedido;
import pt.studymatch.grupos.api.GeracaoResposta;
import pt.studymatch.grupos.api.GeracaoResumo;
import pt.studymatch.grupos.api.GerarGruposPedido;
import pt.studymatch.grupos.servico.ServicoGrupos;

@RestController
@RequestMapping("/api")
public class ControladorGrupos {

    private final ServicoGrupos servico;

    public ControladorGrupos(ServicoGrupos servico) {
        this.servico = servico;
    }

    @PostMapping("/contextos-grupos")
    public ResponseEntity<ContextoResposta> criarContexto(@RequestBody CriarContextoPedido pedido) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servico.criarContexto(pedido));
    }

    @GetMapping("/contextos-grupos/{id}")
    public ContextoResposta obterContexto(@PathVariable Long id) {
        return servico.obterContexto(id);
    }

    @PostMapping("/contextos-grupos/{id}/geracoes")
    public ResponseEntity<GeracaoResposta> gerarGrupos(@PathVariable Long id,
                                                       @RequestBody(required = false) GerarGruposPedido pedido) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servico.gerarGrupos(id, pedido));
    }

    @GetMapping("/contextos-grupos/{id}/geracoes")
    public List<GeracaoResumo> listarGeracoes(@PathVariable Long id) {
        return servico.listarGeracoes(id);
    }

    @GetMapping("/geracoes/{idGeracao}")
    public GeracaoResposta obterGeracao(@PathVariable Long idGeracao) {
        return servico.obterGeracao(idGeracao);
    }
}
