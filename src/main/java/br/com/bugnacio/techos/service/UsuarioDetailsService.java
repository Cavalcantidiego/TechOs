package br.com.bugnacio.techos.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.com.bugnacio.techos.model.Usuario;
import br.com.bugnacio.techos.repository.UsuarioRepository;

// O Spring Security chama esta classe no login: ela busca o usuário no NOSSO banco
// e entrega para o Spring conferir a senha.
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        // roles("ADMIN") cria a autoridade ROLE_ADMIN (usada em hasRole("ADMIN")).
        // disabled(true) impede o login de usuário inativo.
        return User.withUsername(usuario.getUsername())
                .password(usuario.getSenha())
                .roles(usuario.getPerfil().name())
                .disabled(!usuario.isAtivo())
                .build();
    }
}