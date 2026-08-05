package br.com.gestaomatriculasacademicas.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "turma")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30, unique = true)
    private String codigo;

    @Column(nullable = false, length = 10)
    private String semestre;

    @Column(name = "capacidade_maxima", nullable = false)
    private Integer capacidadeMaxima;

    @Column(name = "vagas_ocupadas", nullable = false)
    @Builder.Default
    private Integer vagasOcupadas = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusTurma status = StatusTurma.ABERTA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime criadoEm = LocalDateTime.now();

    public boolean temVagaDisponivel() {
        return vagasOcupadas < capacidadeMaxima;
    }

    public void ocuparVaga() {
        this.vagasOcupadas = this.vagasOcupadas + 1;
    }

    public void liberarVaga() {
        if (this.vagasOcupadas > 0) {
            this.vagasOcupadas = this.vagasOcupadas - 1;
        }
    }
}

