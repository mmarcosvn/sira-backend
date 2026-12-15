package br.com.sira.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import br.com.sira.model.Usuario;

@Entity
@Table(name = "reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sala_id")
    private Sala sala;
    
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @NotBlank
    private String responsavel;

    @NotBlank
    private String atividade;

    @NotNull
    private LocalDate data;

    @NotNull
    private LocalTime inicio;

    @NotNull
    private LocalTime fim;

    private Integer participantes;
    private String turno;
    private String status = "CONFIRMADA";

    public Reserva() {}

    public Long getId() { 
    	return id; 
    }
    
    public void setId(Long id) { 
    	this.id = id;
    }
    
    public Sala getSala() { 
    	return sala;
    }
    
    public void setSala(Sala sala) { 
    	this.sala = sala; 
    }
    
    public String getResponsavel() { 
    	return responsavel; 
    }
    
    public void setResponsavel(String responsavel) { 
    	this.responsavel = responsavel; 
    }
    
    public String getAtividade() { 
    	return atividade;
    }
    
    public void setAtividade(String atividade) { 
    	this.atividade = atividade; 
    }
    
    public LocalDate getData() { 
    	return data; 
    }
    
    public void setData(LocalDate data) { 
    	this.data = data;
    }
    
    public LocalTime getInicio() { 
    	return inicio; 
    }
    
    public void setInicio(LocalTime inicio) { 
    	this.inicio = inicio; 
    }
    
    public LocalTime getFim() { 
    	return fim; 
    }
    
    public void setFim(LocalTime fim) { 
    	this.fim = fim; 
    }
    
    public Integer getParticipantes() { 
    	return participantes; 
    }
    
    public void setParticipantes(Integer participantes) { 
    	this.participantes = participantes;
    }
    
    public String getTurno() { 
    	return turno; 
    }
    
    public void setTurno(String turno) { 
    	this.turno = turno; 
    }
    
    public String getStatus() { 
    	return status; 
    }
    
    public void setStatus(String status) { 
    	this.status = status;
    }
    
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
}
