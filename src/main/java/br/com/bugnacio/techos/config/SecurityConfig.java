package br.com.bugnacio.techos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import br.com.bugnacio.techos.model.Perfil;
import br.com.bugnacio.techos.model.Usuario;
import br.com.bugnacio.techos.repository.UsuarioRepository;

// Regras de segurança: quem pode entrar e o que cada perfil acessa.
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // permite proteger métodos com @PreAuthorize
public class SecurityConfig {

    // BCrypt: codifica e confere as senhas.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // O Spring lê as regras de cima para baixo e vale a PRIMEIRA que combinar.
    // Por isso as regras mais específicas vêm antes das mais gerais.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Públicas: tela de login, estilos, scripts e página de erro
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**",
                                 "/webjars/**", "/favicon.ico", "/error").permitAll()

                // Somente ADMIN gerencia usuários
                .requestMatchers("/usuarios/**").hasRole("ADMIN")

                // Excluir cliente, equipamento ou OS: só ADMIN
                .requestMatchers(HttpMethod.POST,
                        "/clientes/*/excluir", "/equipamentos/*/excluir", "/os/*/excluir")
                    .hasRole("ADMIN")

                // Estoque: o OPERACIONAL só CONSULTA (lista, histórico e busca de peças)
                .requestMatchers("/estoque", "/estoque/historico", "/estoque/sugestoes")
                    .hasAnyRole("ADMIN", "OPERACIONAL")
                .requestMatchers("/estoque/**").hasRole("ADMIN")

                // Clientes, equipamentos e OS: os dois perfis consultam e registram
                .requestMatchers("/clientes/**", "/equipamentos/**", "/os/**")
                    .hasAnyRole("ADMIN", "OPERACIONAL")

                // Qualquer outra rota (painel...) exige estar logado
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            // Logado, mas sem permissão: mostra uma página explicando
            .exceptionHandling(e -> e.accessDeniedPage("/acesso-negado"));

        return http.build();
    }

    // Cria contas de teste só se ainda não existirem.
    // As senhas padrão são só para TESTE LOCAL (dá para trocar no application-local.properties).
    @Bean
    public CommandLineRunner criarUsuariosIniciais(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${techos.admin-senha-inicial:Admin@123}") String senhaAdmin,
            @Value("${techos.operador-senha-inicial:Operador@123}") String senhaOperador) {

        return args -> {
            if (usuarioRepository.findByUsername("admin").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNome("Administrador");
                admin.setUsername("admin");
                admin.setSenha(passwordEncoder.encode(senhaAdmin));
                admin.setPerfil(Perfil.ADMIN);
                admin.setAtivo(true);
                usuarioRepository.save(admin);
            }

            if (usuarioRepository.findByUsername("operador").isEmpty()) {
                Usuario operador = new Usuario();
                operador.setNome("Funcionário Operacional");
                operador.setUsername("operador");
                operador.setSenha(passwordEncoder.encode(senhaOperador));
                operador.setPerfil(Perfil.OPERACIONAL);
                operador.setAtivo(true);
                usuarioRepository.save(operador);
            }
        };
    }
}