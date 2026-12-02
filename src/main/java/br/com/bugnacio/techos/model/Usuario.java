package br.com.bugnacio.techos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Quem pode entrar no sistema. Vira a tabela "usuario" no MySQL.
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome do funcionário.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    @Column(nullable = false)
    private String nome;

    // Nome usado para entrar. unique = true impede dois usuários iguais.
    @NotBlank(message = "Informe o usuário (login).")
    @Size(min = 3, max = 30, message = "O usuário deve ter entre 3 e 30 caracteres.")
    @Pattern(regexp = "^[A-Za-z0-9._-]*$",
             message = "Use apenas letras, números, ponto, hífen e sublinhado (sem espaços).")
    @Column(nullable = false, unique = true)
    private String username;

    // Guarda SOMENTE a senha codificada (BCrypt), nunca a senha digitada.
    @Column(nullable = false)
    private String senha;

    @NotNull(message = "Selecione o perfil.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Perfil perfil;

    // Usuário inativo não consegue entrar, mas continua no banco.
    @Column(nullable = false)
    private boolean ativo = true;

    public Usuario() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}