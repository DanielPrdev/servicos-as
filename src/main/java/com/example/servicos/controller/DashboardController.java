package com.example.servicos.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.servicos.model.Atividade;
import com.example.servicos.model.Usuario;
import com.example.servicos.service.AtividadeService;
import com.example.servicos.service.PeriodoFiltro;
import com.example.servicos.service.RelatorioPdfService;
import com.example.servicos.service.UsuarioService;

@Controller
public class DashboardController {

    private final UsuarioService usuarioService;
    private final AtividadeService atividadeService;
    private final RelatorioPdfService relatorioPdfService;

    public DashboardController(UsuarioService usuarioService, AtividadeService atividadeService,
            RelatorioPdfService relatorioPdfService) {
        this.usuarioService = usuarioService;
        this.atividadeService = atividadeService;
        this.relatorioPdfService = relatorioPdfService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "todos") String periodo, HttpSession session, Model model) {
        Usuario usuario = usuarioLogado(session);
        if (usuario == null) {
            return "redirect:/";
        }

        PeriodoFiltro filtro = PeriodoFiltro.from(periodo);
        model.addAttribute("usuario", usuario);
        model.addAttribute("periodo", filtro.getValor());
        model.addAttribute("hoje", LocalDate.now());
        model.addAttribute("atividades", atividadeService.listar(usuario, filtro));
        return "dashboard";
    }

    @PostMapping("/atividades")
    public String salvarAtividade(@RequestParam String cliente, @RequestParam String endereco,
            @RequestParam BigDecimal valor, @RequestParam(required = false) String descricao,
            @RequestParam LocalDate data, @RequestParam LocalTime hora, HttpSession session,
            RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioLogado(session);
        if (usuario == null) {
            return "redirect:/";
        }

        atividadeService.salvar(cliente, endereco, valor, descricao, data, hora, usuario);
        redirectAttributes.addFlashAttribute("sucesso", "Serviço salvo com sucesso.");
        return "redirect:/dashboard";
    }

    @PostMapping("/atividades/{id}/excluir")
    public String excluirAtividade(@PathVariable Long id, @RequestParam(defaultValue = "todos") String periodo,
            HttpSession session, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioLogado(session);
        if (usuario == null) {
            return "redirect:/";
        }

        if (atividadeService.excluir(id, usuario)) {
            redirectAttributes.addFlashAttribute("sucesso", "Atividade apagada.");
        }
        return "redirect:/dashboard?periodo=" + PeriodoFiltro.from(periodo).getValor();
    }

    @GetMapping("/atividades/exportar")
    public ResponseEntity<byte[]> exportar(@RequestParam(defaultValue = "todos") String periodo, HttpSession session)
            throws Exception {
        Usuario usuario = usuarioLogado(session);
        if (usuario == null) {
            return ResponseEntity.status(302).header(HttpHeaders.LOCATION, "/").build();
        }

        PeriodoFiltro filtro = PeriodoFiltro.from(periodo);
        List<Atividade> atividades = atividadeService.listar(usuario, filtro);
        byte[] pdf = relatorioPdfService.gerarCronograma(usuario, filtro, atividades);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("cronograma-" + filtro.getValor() + ".pdf").build()
                                .toString())
                .body(pdf);
    }

    private Usuario usuarioLogado(HttpSession session) {
        Object usuarioId = session.getAttribute(AuthController.USUARIO_ID_SESSAO);
        if (!(usuarioId instanceof Long id)) {
            return null;
        }
        return usuarioService.buscarPorId(id).orElse(null);
    }

}
