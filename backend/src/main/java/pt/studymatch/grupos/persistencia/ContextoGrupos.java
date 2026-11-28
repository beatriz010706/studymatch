package pt.studymatch.grupos.persistencia;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Contexto em que os grupos são gerados (cadeira, projeto, trabalho...). */
@Entity
@Table(name = "contextos_grupos")
public class ContextoGrupos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    @ElementCollection
    @CollectionTable(name = "contexto_grupos_estudantes", joinColumns = @JoinColumn(name = "contexto_id"))
    @Column(name = "estudante_id")
    private List<Long> estudanteIds = new ArrayList<>();

    public ContextoGrupos() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }
    public List<Long> getEstudanteIds() { return estudanteIds; }
    public void setEstudanteIds(List<Long> estudanteIds) { this.estudanteIds = estudanteIds; }
}
