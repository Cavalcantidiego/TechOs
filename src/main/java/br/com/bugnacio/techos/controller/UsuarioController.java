package br.com.bugnacio.techos.controller;

import java.security.Principal;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.bugnacio.techos.model.Perfil;
import br.com.bugnacio.techos.model.Usuario;
import br.com.bugnacio.techos.repository.UsuarioRepository;
import jakarta.validation.Valid;

// Gerenciamento de usuários. Só o ADMIN chega aqui (regra na SecurityConfig).
// Não existe "excluir usuário": só ativar/desativar o acesso.
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private static final int TAMANHO_MIN_SENHA = 8;

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    // Lista de perfis para o campo de seleção do formulário
    @ModelAttribute("perfis")
    public Perfil[] perfis() {
        return Perfil.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", repo.findAll(Sort.by("nome")));
        return "usuarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuarios/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes redirect) {
        Optional<Usuario> u = repo.findById(id);
        if (u.isEmpty()) {
            redirect.addFlashAttribute("erro", "Usuário não encontrado.");
            return "redirect:/usuarios";
        }
        model.addAttribute("usuario", u.get());
        return "usuarios/form";
    }

    // A senha digitada chega no parâmetro "novaSenha" (NÃO no campo "senha" da entidade,
    // que guarda o hash). Ela é sempre codificada com BCrypt antes de gravar.
    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("usuario") Usuario form, BindingResult result,
            @RequestParam(value = "novaSenha", required = false) String novaSenha,
            Principal logado, Model model, RedirectAttributes redirect) {

        boolean novo = form.getId() == null;
        String username = form.getUsername() == null ? "" : form.getUsername().trim().toLowerCase();
        boolean temSenha = novaSenha != null && !novaSenha.isBlank();
        String erroSenha = null;

        // Username repetido (só no cadastro; o username não muda depois de criado)
        if (novo && !username.isEmpty() && repo.existsByUsernameIgnoreCase(username)) {
            result.rejectValue("username", "duplicado", "Já existe um usuário com este nome de login.");
        }

        // Senha: obrigatória no cadastro; na edição só se quiser redefinir
        if (novo && !temSenha) {
            erroSenha = "Informe a senha.";
        } else if (temSenha && novaSenha.length() < TAMANHO_MIN_SENHA) {
            erroSenha = "A senha deve ter pelo menos " + TAMANHO_MIN_SENHA + " caracteres.";
        }

        // Na edição, carrega o usuário que já existe no banco
        Usuario atual = null;
        if (!novo) {
            atual = repo.findById(form.getId()).orElse(null);
            if (atual == null) {
                redirect.addFlashAttribute("erro", "Usuário não encontrado.");
                return "redirect:/usuarios";
            }
            boolean perdeAdmin = form.getPerfil() != Perfil.ADMIN || !form.isAtivo();

            // Ninguém tira o próprio acesso de administrador (evita se trancar para fora)
            if (atual.getUsername().equalsIgnoreCase(logado.getName()) && perdeAdmin) {
                result.rejectValue("perfil", "proprio",
                        "Você não pode remover seu próprio acesso de administrador nem se desativar.");
            }
            // Sempre deve sobrar pelo menos 1 administrador ativo
            else if (atual.getPerfil() == Perfil.ADMIN && atual.isAtivo() && perdeAdmin
                    && repo.countByPerfilAndAtivoTrue(Perfil.ADMIN) <= 1) {
                result.rejectValue("perfil", "ultimo",
                        "Este é o último administrador ativo e não pode ser rebaixado ou desativado.");
            }
        }

        if (result.hasErrors() || erroSenha != null) {
            model.addAttribute("erroSenha", erroSenha);
            return "usuarios/form";
        }

        // Copia só os campos permitidos (a senha NUNCA vem direto do formulário)
        Usuario u = novo ? new Usuario() : atual;
        if (novo) u.setUsername(username);
        u.setNome(form.getNome().trim());
        u.setPerfil(form.getPerfil());
        u.setAtivo(form.isAtivo());
        if (temSenha) u.setSenha(encoder.encode(novaSenha));
        repo.save(u);

        redirect.addFlashAttribute("mensagem", novo ? "Usuário criado." : "Usuário atualizado.");
        return "redirect:/usuarios";
    }
}