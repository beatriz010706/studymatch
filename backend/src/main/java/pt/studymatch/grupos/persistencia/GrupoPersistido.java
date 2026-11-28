package pt.studymatch.grupos.persistencia;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "grupos_gerados")
public class GrupoPersistido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "geracao_id")
    private GeracaoGrupos geracao;

    private int numero;
    private double pontuacao;
    private double mediaDoGrupo;
    private double cobertura;
    private int numeroColdStart;

    @Column(length = 500)
    private String explicacao;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "grupo_membros", joinColumns = @JoinColumn(name = "grupo_id"))
    private List<MembroGrupo> membros = new ArrayList<>();

    public GrupoPersistido() {
    }

    public Long getId() { return id; }
    public GeracaoGrupos getGeracao() { return geracao; }
    public void setGeracao(GeracaoGrupos geracao) { this.geracao = geracao; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public double getPontuacao() { return pontuacao; }
    public void setPontuacao(double pontuacao) { this.pontuacao = pontuacao; }
    public double getMediaDoGrupo() { return mediaDoGrupo; }
    public void setMediaDoGrupo(double mediaDoGrupo) { this.mediaDoGrupo = mediaDoGrupo; }
    public double getCobertura() { return cobertura; }
    public void setCobertura(double cobertura) { this.cobertura = cobertura; }
    public int getNumeroColdStart() { return numeroColdStart; }
    public void setNumeroColdStart(int numeroColdStart) { this.numeroColdStart = numeroColdStart; }
    public String getExplicacao() { return explicacao; }
    public void setExplicacao(String explicacao) { this.explicacao = explicacao; }
    public List<MembroGrupo> getMembros() { return membros; }
    public void setMembros(List<MembroGrupo> membros) { this.membros = membros; }
}
