package com.example.demo.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entidade.AreaPesca;
import com.example.demo.entidade.Especie;
import com.example.demo.entidade.Usuario;
import com.example.demo.repository.EspecieRepository;
import com.example.demo.service.AreaPescaService;
import com.example.demo.service.SessaoUsuario;
import com.example.demo.service.SessionCounterService;
import com.example.demo.service.UsuarioService;

@Controller
public class AdminController {

    private final SessionCounterService sessionCounterService;
    private final UsuarioService usuarioService;
    private final EspecieRepository especieRepository;
    private final AreaPescaService areaPescaService;
    private final SessaoUsuario sessao;

    public AdminController(SessionCounterService sessionCounterService,
                           UsuarioService usuarioService,
                           EspecieRepository especieRepository,
                           AreaPescaService areaPescaService,
                           SessaoUsuario sessao) {
        this.sessionCounterService = sessionCounterService;
        this.usuarioService = usuarioService;
        this.especieRepository = especieRepository;
        this.areaPescaService = areaPescaService;
        this.sessao = sessao;
    }

    @GetMapping("/admin")
    public String adminDashboard(@RequestParam(required = false) String search,
                                @RequestParam(required = false) String status,
                                @RequestParam(required = false) String role,
                                Model model) {
        if (sessionCounterService.getActiveSessionsCount() == 0) {
            sessionCounterService.setActiveSessions(3);
        }

        List<Usuario> usuarios = buscarUsuarios(search, status, role);
        List<Usuario> allUsers = usuarioService.findAll();

        model.addAttribute("totalUsers", allUsers.size());
        model.addAttribute("activeUsers", contarUsuariosAtivos(allUsers));
        model.addAttribute("blockedUsers", contarUsuariosBloqueados(allUsers));
        model.addAttribute("admins", contarAdmins(allUsers));
        model.addAttribute("displayedUsers", usuarios.size());
        model.addAttribute("activeSessions", sessionCounterService.getActiveSessionsCount());
        model.addAttribute("userList", usuarios);
        model.addAttribute("searchQuery", search);
        model.addAttribute("statusFilter", status);
        model.addAttribute("roleFilter", role);
        model.addAttribute("especies", especieRepository.findAll());
        model.addAttribute("recentActivities", List.of(
            "Usuário administrador atualizou permissões",
            "Pedido #478 processado com sucesso",
            "Backup automático realizado",
            "Ações de manutenção do painel de usuários concluídas"
        ));

        return "admin";
    }

    @GetMapping("/admin/usuarios")
    public String listarUsuarios(@RequestParam(required = false) String search,
                                @RequestParam(required = false) String status,
                                @RequestParam(required = false) String role,
                                Model model) {
        List<Usuario> usuarios = buscarUsuarios(search, status, role);
        List<Usuario> allUsers = usuarioService.findAll();

        model.addAttribute("totalUsers", allUsers.size());
        model.addAttribute("activeUsers", contarUsuariosAtivos(allUsers));
        model.addAttribute("blockedUsers", contarUsuariosBloqueados(allUsers));
        model.addAttribute("admins", contarAdmins(allUsers));
        model.addAttribute("displayedUsers", usuarios.size());
        model.addAttribute("userList", usuarios);
        model.addAttribute("searchQuery", search);
        model.addAttribute("statusFilter", status);
        model.addAttribute("roleFilter", role);

        return "admin-usuarios";
    }

    @GetMapping("/admin/usuarios/{id}/editar")
    public String editarUsuario(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        model.addAttribute("usuario", usuario);
        return "admin-edit-usuario";
    }

    @PostMapping("/admin/usuarios")
    public String criarUsuario(@ModelAttribute Usuario usuario, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.save(usuario);
            redirectAttributes.addFlashAttribute("message", "Usuário criado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/especies")
    public String criarEspecie(@ModelAttribute Especie especie,
                              @RequestParam(value = "foto", required = false) MultipartFile foto,
                              RedirectAttributes redirectAttributes) {
        if (especie.getNomeComum() == null || especie.getNomeComum().isBlank()) {
            redirectAttributes.addFlashAttribute("message", "O nome comum do peixe é obrigatório.");
            return "redirect:/admin";
        }

        if (foto == null || foto.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Escolha uma foto do peixe para cadastrar.");
            return "redirect:/admin";
        }

        if (foto.getSize() > 2L * 1024 * 1024) {
            redirectAttributes.addFlashAttribute("message", "A foto deve ter no máximo 2 MB.");
            return "redirect:/admin";
        }

        String tipo = foto.getContentType();
        if (!"image/jpeg".equals(tipo) && !"image/png".equals(tipo)) {
            redirectAttributes.addFlashAttribute("message", "Envie uma foto JPG ou PNG.");
            return "redirect:/admin";
        }

        try {
            byte[] bytes = foto.getBytes();
            boolean jpeg = bytes.length >= 3 && (bytes[0] & 0xff) == 0xff
                    && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
            boolean png = bytes.length >= 8 && (bytes[0] & 0xff) == 0x89
                    && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
            if (("image/jpeg".equals(tipo) && !jpeg)
                    || ("image/png".equals(tipo) && !png)
                    || ImageIO.read(new ByteArrayInputStream(bytes)) == null) {
                redirectAttributes.addFlashAttribute("message", "O arquivo escolhido não é uma foto válida.");
                return "redirect:/admin";
            }
            especie.setFotoDataUri("data:" + tipo + ";base64," + Base64.getEncoder().encodeToString(bytes));
        } catch (IOException ex) {
            redirectAttributes.addFlashAttribute("message", "Não foi possível ler a foto. Tente novamente.");
            return "redirect:/admin";
        }

        especie.setTamanhoMinimo(null);
        especieRepository.save(especie);
        redirectAttributes.addFlashAttribute("message", "Peixe cadastrado com sucesso!");
        return "redirect:/admin";
    }

    @PostMapping("/admin/usuarios/{id}")
    public String salvarUsuario(@PathVariable Long id,
                               @RequestParam String nome,
                               @RequestParam String email,
                               @RequestParam String login,
                               @RequestParam String role,
                               @RequestParam String status,
                               @RequestParam(required = false) String senha,
                               RedirectAttributes redirectAttributes) {
        try {
            Usuario usuarioAtualizado = new Usuario();
            usuarioAtualizado.setNome(nome);
            usuarioAtualizado.setEmail(email);
            usuarioAtualizado.setLogin(login);
            usuarioAtualizado.setRole(role);
            usuarioAtualizado.setStatus(status);
            usuarioAtualizado.setAdmin("ADMIN".equalsIgnoreCase(role));
            if (senha != null && !senha.isBlank()) {
                usuarioAtualizado.setSenha(senha);
            }

            usuarioService.update(id, usuarioAtualizado);
            redirectAttributes.addFlashAttribute("message", "Usuário atualizado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/admin/usuarios/{id}/bloquear")
    public String bloquearUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.blockUser(id);
            redirectAttributes.addFlashAttribute("message", "Usuário bloqueado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/usuarios/{id}/desbloquear")
    public String desbloquearUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.unblockUser(id);
            redirectAttributes.addFlashAttribute("message", "Usuário desbloqueado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/usuarios/{id}/deletar")
    public String deletarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Usuário excluído com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }

        return "redirect:/admin";
    }

    // --------------------------------------------------------------- Áreas

    @GetMapping("/admin/areas")
    public String listarAreas(Model model) {
        List<AreaPesca> areas = areaPescaService.listarTodas();

        model.addAttribute("areas", areas);
        model.addAttribute("totalAreas", areas.size());
        model.addAttribute("areasAtivas", areas.stream().filter(AreaPesca::isAtivo).count());
        model.addAttribute("areasProibidas", areaPescaService.contarPorTipo(areas, AreaPesca.TIPO_PROIBIDA));
        model.addAttribute("areasPreservacao", areaPescaService.contarPorTipo(areas, AreaPesca.TIPO_PRESERVACAO));

        return "admin-areas";
    }

    @GetMapping("/admin/areas/nova")
    public String novaArea(Model model) {
        AreaPesca area = new AreaPesca();
        area.setTipo(AreaPesca.TIPO_PERMITIDA);
        area.setAtivo(true);

        model.addAttribute("area", area);
        model.addAttribute("modoEdicao", false);
        model.addAttribute("tipos", AreaPescaService.TIPOS);

        return "admin-area-form";
    }

    @GetMapping("/admin/areas/{id}/editar")
    public String editarArea(@PathVariable Long id, Model model) {
        AreaPesca area = areaPescaService.buscar(id)
                .orElseThrow(() -> new RuntimeException("Área não encontrada!"));

        model.addAttribute("area", area);
        model.addAttribute("modoEdicao", true);
        model.addAttribute("tipos", AreaPescaService.TIPOS);

        return "admin-area-form";
    }

    @PostMapping("/admin/areas")
    public String criarArea(@ModelAttribute("area") AreaPesca area,
                           @RequestParam(name = "ativo", defaultValue = "false") boolean ativo,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        return salvarArea(area, ativo, false, model, redirectAttributes);
    }

    @PostMapping("/admin/areas/{id}")
    public String atualizarArea(@PathVariable Long id,
                               @ModelAttribute("area") AreaPesca area,
                               @RequestParam(name = "ativo", defaultValue = "false") boolean ativo,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        area.setId(id);
        return salvarArea(area, ativo, true, model, redirectAttributes);
    }

    private String salvarArea(AreaPesca area, boolean ativo, boolean modoEdicao,
                              Model model, RedirectAttributes redirectAttributes) {
        area.setAtivo(ativo);

        try {
            String autor = sessao.getUsuario() != null ? sessao.getUsuario().getNome() : "Sistema";
            areaPescaService.salvar(area, autor);
            redirectAttributes.addFlashAttribute("message",
                    modoEdicao ? "Área atualizada com sucesso!" : "Área cadastrada com sucesso!");
            return "redirect:/admin/areas";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("area", area);
            model.addAttribute("modoEdicao", modoEdicao);
            model.addAttribute("tipos", AreaPescaService.TIPOS);
            model.addAttribute("erroArea", ex.getMessage());
            return "admin-area-form";
        }
    }

    @PostMapping("/admin/areas/{id}/status")
    public String alternarStatusArea(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            areaPescaService.alternarStatus(id);
            redirectAttributes.addFlashAttribute("message", "Status da área atualizado!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/areas";
    }

    @PostMapping("/admin/areas/{id}/deletar")
    public String deletarArea(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            areaPescaService.excluir(id);
            redirectAttributes.addFlashAttribute("message", "Área excluída com sucesso!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/areas";
    }

    private List<Usuario> buscarUsuarios(String search, String status, String role) {
        List<Usuario> usuarios = usuarioService.findAll();

        if (search != null && !search.isBlank()) {
            usuarios = usuarioService.search(search);
        }

        if (status != null && !status.isBlank() && !"all".equalsIgnoreCase(status)) {
            usuarios = usuarios.stream()
                .filter(usuario -> status.equalsIgnoreCase(usuario.getStatus()))
                .collect(Collectors.toList());
        }

        if (role != null && !role.isBlank() && !"all".equalsIgnoreCase(role)) {
            usuarios = usuarios.stream()
                .filter(usuario -> role.equalsIgnoreCase(usuario.getRole()))
                .collect(Collectors.toList());
        }

        return usuarios;
    }

    private long contarUsuariosAtivos(List<Usuario> usuarios) {
        return usuarios.stream()
            .filter(usuario -> "Ativa".equalsIgnoreCase(usuario.getStatus()))
            .count();
    }

    private long contarUsuariosBloqueados(List<Usuario> usuarios) {
        return usuarios.stream()
            .filter(usuario -> "Suspensa".equalsIgnoreCase(usuario.getStatus()))
            .count();
    }

    private long contarAdmins(List<Usuario> usuarios) {
        return usuarios.stream()
            .filter(usuario -> "ADMIN".equalsIgnoreCase(usuario.getRole()))
            .count();
    }
}
