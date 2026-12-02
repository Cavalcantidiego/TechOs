package br.com.bugnacio.techos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.bugnacio.techos.model.Perfil;
import br.com.bugnacio.techos.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // O Spring Data cria a consulta sozinho pelo nome do método
    Optional<Usuario> findByUsername(String username);

    // Mesma busca, sem diferenciar maiúscula de minúscula (usada no login)
    Optional<Usuario> findByUsernameIgnoreCase(String username);

    // Impede cadastrar dois usuários com o mesmo username
    boolean existsByUsernameIgnoreCase(String username);

    // Quantos usuários ATIVOS existem com esse perfil (protege o último administrador)
    long countByPerfilAndAtivoTrue(Perfil perfil);
}