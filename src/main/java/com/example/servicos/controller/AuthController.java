package com.example.servicos.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.servicos.model.Usuario;
import com.example.servicos.service.UsuarioService;

@Controller
public class AuthController {

    public static final String USUARIO_ID_SESSAO = "usuarioId";

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String login(HttpSession session) {
        if (session.getAttribute(USUARIO_ID_SESSAO) != null) {
            return "redirect:/dashboard";
        }
        return "index";
    }

    @PostMapping("/login")
    public String autenticar(@RequestParam String email, @RequestParam String senha, HttpSession session,
            RedirectAttributes redirectAttributes) {
        return usuarioService.autenticar(email, senha)
                .map(usuario -> criarSessao(usuario, session))
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("erro", "E-mail ou senha inválidos.");
                    return "redirect:/";
                });
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome, @RequestParam String email, @RequestParam String senha,
            @RequestParam String confirmacaoSenha, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.cadastrar(nome, email, senha, confirmacaoSenha);
            return criarSessao(usuario, session);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            redirectAttributes.addFlashAttribute("nome", nome);
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/cadastro";
        }
    }

    @GetMapping("/logout")
    public String sair(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private String criarSessao(Usuario usuario, HttpSession session) {
        session.setAttribute(USUARIO_ID_SESSAO, usuario.getId());
        return "redirect:/dashboard";
    }
}
