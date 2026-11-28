package pt.studymatch.grupos.persistencia;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Uma execução do algoritmo sobre um contexto (momento em que os grupos foram gerados). */
@Entity
@Table(name = "geracoes_grupos")
public class GeracaoGrupos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contexto_id")
    private ContextoGrupos contexto;

    private LocalDateTime dataGeracao;
    private long semente;
    private double pesoCobertura;
    private double pesoEquilibrio;
    private double pesoColdStart;
    private double limiarCompetencia;
    private double pontuacaoGlobal;

    @OneToMany(mappedBy = "geracao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<GrupoPersistido> grupos = new ArrayList<>();

    public GeracaoGrupos() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ContextoGrupos getContexto() { return contexto; }
    public void setContexto(ContextoGrupos contexto) { this.contexto = contexto; }
    public LocalDateTime getDataGeracao() { return dataGeracao; }
    public void setDataGeracao(LocalDateTime dataGeracao) { this.dataGeracao = dataGeracao; }
    public long getSemente() { return semente; }
    public void setSemente(long semente) { this.semente = semente; }
    public double getPesoCobertura() { return pesoCobertura; }
    public void setPesoCobertura(double pesoCobertura) { this.pesoCobertura = pesoCobertura; }
    public double getPesoEquilibrio() { return pesoEquilibrio; }
    public void setPesoEquilibrio(double pesoEquilibrio) { this.pesoEquilibrio = pesoEquilibrio; }
    public double getPesoColdStart() { return pesoColdStart; }
    public void setPesoColdStart(double pesoColdStart) { this.pesoColdStart = pesoColdStart; }
    public double getLimiarCompetencia() { return limiarCompetencia; }
    public void setLimiarCompetencia(double limiarCompetencia) { this.limiarCompetencia = limiarCompetencia; }
    public double getPontuacaoGlobal() { return pontuacaoGlobal; }
    public void setPontuacaoGlobal(double pontuacaoGlobal) { this.pontuacaoGlobal = pontuacaoGlobal; }
    public List<GrupoPersistido> getGrupos() { return grupos; }
    public void setGrupos(List<GrupoPersistido> grupos) { this.grupos = grupos; }
}
