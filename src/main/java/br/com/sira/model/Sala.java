
package br.com.sira.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "salas")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome da sala é obrigatório.")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    @Column(nullable = false, length = 120)
    private String nome;

    @NotNull(message = "A capacidade é obrigatória.")
    @Min(value = 1, message = "A capacidade deve ser de pelo menos 1 pessoa.")
    @Column(nullable = false)
    private Integer capacidade;

    @NotBlank(message = "O tipo de atividade é obrigatório.")
    @Size(max = 50, message = "O tipo deve ter no máximo 50 caracteres.")
    @Column(nullable = false, length = 50)
    private String tipoAtividade;

    @Size(max = 1000, message = "Os recursos devem ter no máximo 1000 caracteres.")
    @Column(length = 1000)
    private String recursos;

    @Size(max = 150, message = "A localização deve ter no máximo 150 caracteres.")
    @Column(length = 150)
    private String localizacao;

    @NotBlank(message = "Os turnos disponíveis são obrigatórios.")
    @Size(max = 50, message = "Os turnos devem ter no máximo 50 caracteres.")
    @Column(length = 50)
    private String turnosDisponiveis = "MANHÃ,TARDE,NOITE";

    @Column(nullable = false)
    private boolean ativa = true;

    public Sala() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    public String getTipoAtividade() {
        return tipoAtividade;
    }

    public void setTipoAtividade(String tipoAtividade) {
        this.tipoAtividade = tipoAtividade;
    }

    public String getRecursos() {
        return recursos;
    }

    public void setRecursos(String recursos) {
        this.recursos = recursos;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public String getTurnosDisponiveis() {
        return turnosDisponiveis;
    }

    public void setTurnosDisponiveis(String turnosDisponiveis) {
        this.turnosDisponiveis = turnosDisponiveis;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }
}
