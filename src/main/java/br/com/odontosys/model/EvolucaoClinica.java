package br.com.odontosys.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name="evolucoes_clinicas")
public class EvolucaoClinica {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="consulta_id", nullable=false)
    private Consulta consulta;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="dentista_id", nullable=false)
    private Dentista dentista;
    @Column(nullable=false, columnDefinition="TEXT")
    private String texto;
    @Column(nullable=false)
    private LocalDateTime dataRegistro;

    protected EvolucaoClinica() {}
    public EvolucaoClinica(Consulta consulta, Dentista dentista, String texto, LocalDateTime dataRegistro) {
        this.consulta = consulta;
        this.dentista = dentista;
        this.texto = texto;
        this.dataRegistro = dataRegistro;
    }
    public Long getId() { return id; }
    public Consulta getConsulta() { return consulta; }
    public Dentista getDentista() { return dentista; }
    public String getTexto() { return texto; }
    public LocalDateTime getDataRegistro() { return dataRegistro; }
}
