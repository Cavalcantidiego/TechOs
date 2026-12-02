package br.com.bugnacio.techos.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Coloca 2 informações em TODAS as telas:
//   usuarioNome -> quem está logado
//   ehAdmin     -> true se for ADMIN (as telas usam para esconder botões)
// Esconder o botão é só estética: quem bloqueia de verdade é a SecurityConfig.
@ControllerAdvice
public class DadosDoUsuarioAdvice {

    private Authentication logado() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || a instanceof AnonymousAuthenticationToken || !a.isAuthenticated()) {
            return null;
        }
        return a;
    }

    @ModelAttribute("usuarioNome")
    public String usuarioNome() {
        Authentication a = logado();
        return a == null ? null : a.getName();
    }

    @ModelAttribute("ehAdmin")
    public boolean ehAdmin() {
        Authentication a = logado();
        return a != null && a.getAuthorities().stream()
                .anyMatch(x -> "ROLE_ADMIN".equals(x.getAuthority()));
    }
}