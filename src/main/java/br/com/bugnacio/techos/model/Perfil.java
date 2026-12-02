package br.com.bugnacio.techos.model;

// Perfis de acesso do sistema.
// ADMIN: acesso amplo, inclusive gerenciar usuários e excluir registros.
// OPERACIONAL: funcionário do dia a dia (aparece como "Técnico" nas telas).
// O nome vira o "papel" no Spring Security: ROLE_ADMIN e ROLE_OPERACIONAL.
public enum Perfil {
    ADMIN("Administrador"),
    OPERACIONAL("Técnico");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    // Texto mostrado nas telas
    public String getDescricao() {
        return descricao;
    }
}