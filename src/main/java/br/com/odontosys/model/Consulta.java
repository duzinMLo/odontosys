package br.com.odontosys.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name="consultas")
public class Consulta {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="paciente_id", nullable=false)
    private Paciente paciente;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="dentista_id", nullable=false)
    private Dentista dentista;
    @Column(nullable=false)
    private LocalDateTime dataHora;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private StatusConsulta status;

    protected Consulta() {}
    public Consulta(Paciente paciente, Dentista dentista, LocalDateTime dataHora, StatusConsulta status) {
        this.paciente = paciente;
        this.dentista = dentista;
        this.dataHora = dataHora;
        this.status = status;
    }
    public Long getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    public Dentista getDentista() { return dentista; }
    public void setDentista(Dentista dentista) { this.dentista = dentista; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public StatusConsulta getStatus() { return status; }
    public void setStatus(StatusConsulta status) { this.status = status; }
}
