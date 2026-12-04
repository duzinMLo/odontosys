package br.com.odontosys.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name="usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=150)
    private String email;
    @Column(nullable=false, length=255)
    private String senhaHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private Perfil perfil;

    protected Usuario() {}
    public Usuario(String email, String senhaHash, Perfil perfil) {
        this.email = email;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
}
