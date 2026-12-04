package br.com.odontosys.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name="dentistas")
public class Dentista {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="usuario_id", nullable=false, unique=true)
    private Usuario usuario;
    @Column(nullable=false, length=150)
    private String nome;
    @Column(nullable=false, unique=true, length=30)
    private String cro;
    @Column(nullable=false)
    private boolean ativo;

    protected Dentista() {}
    public Dentista(Usuario usuario, String nome, String cro, boolean ativo) {
        this.usuario = usuario;
        this.nome = nome;
        this.cro = cro;
        this.ativo = ativo;
    }
    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCro() { return cro; }
    public void setCro(String cro) { this.cro = cro; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
