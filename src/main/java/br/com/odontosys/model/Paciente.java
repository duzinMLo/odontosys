package br.com.odontosys.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name="pacientes")
public class Paciente {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=150)
    private String nome;
    @Column(nullable=false, unique=true, length=11)
    private String cpf;
    @Column(nullable=false)
    private LocalDate dataNascimento;
    @Column(nullable=false, length=20)
    private String telefone;
    @Column(length=150)
    private String email;

    protected Paciente() {}
    public Paciente(String nome, String cpf, LocalDate dataNascimento, String telefone, String email) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.telefone = telefone;
        this.email = email;
    }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
