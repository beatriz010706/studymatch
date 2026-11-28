package pt.studymatch.grupos.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Fotografia do estudante no momento da geração (os grupos antigos não mudam se o perfil mudar). */
@Embeddable
public class MembroGrupo {

    @Column(name = "estudante_id", nullable = false)
    private Long estudanteId;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "media_normalizada")
    private double mediaNormalizada;

    @Column(name = "cold_start")
    private boolean coldStart;

    @Column(name = "competencias", length = 500)
    private String competencias;

    public MembroGrupo() {
    }

    public MembroGrupo(Long estudanteId, String nome, double mediaNormalizada, boolean coldStart, String competencias) {
        this.estudanteId = estudanteId;
        this.nome = nome;
        this.mediaNormalizada = mediaNormalizada;
        this.coldStart = coldStart;
        this.competencias = competencias;
    }

    public Long getEstudanteId() { return estudanteId; }
    public String getNome() { return nome; }
    public double getMediaNormalizada() { return mediaNormalizada; }
    public boolean isColdStart() { return coldStart; }
    public String getCompetencias() { return competencias; }
}
