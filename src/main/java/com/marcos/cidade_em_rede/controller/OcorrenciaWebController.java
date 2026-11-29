
package com.marcos.cidade_em_rede.controller;

import com.marcos.cidade_em_rede.dto.OcorrenciaRequestDTO;
import com.marcos.cidade_em_rede.dto.OcorrenciaResponseDTO;
import com.marcos.cidade_em_rede.entity.Ocorrencia;
import com.marcos.cidade_em_rede.enums.CategoriaOcorrencia;
import com.marcos.cidade_em_rede.enums.StatusOcorrencia;
import com.marcos.cidade_em_rede.exception.OcorrenciaEncerradaException;
import com.marcos.cidade_em_rede.service.OcorrenciaService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/web/ocorrencias")
public class OcorrenciaWebController {

    private final OcorrenciaService ocorrenciaService;

    public OcorrenciaWebController(OcorrenciaService ocorrenciaService) {
        this.ocorrenciaService = ocorrenciaService;
    }

    @GetMapping
    public String listar(Model model) {

        List<OcorrenciaResponseDTO> ocorrencias =
                ocorrenciaService.listarOcorrencias()
                        .stream()
                        .map(OcorrenciaResponseDTO::new)
                        .toList();

        model.addAttribute("ocorrencias", ocorrencias);
        model.addAttribute("categorias", CategoriaOcorrencia.values());
        model.addAttribute("status", StatusOcorrencia.values());

        return "ocorrencias/lista";
    }

    @GetMapping("/nova")
    public String exibirFormulario(Model model) {

        model.addAttribute("ocorrenciaForm", new OcorrenciaRequestDTO());
        model.addAttribute("categorias", CategoriaOcorrencia.values());

        return "ocorrencias/formulario";
    }

    @PostMapping("/nova")
    public String cadastrar(
            @Valid @ModelAttribute("ocorrenciaForm") OcorrenciaRequestDTO ocorrenciaForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", CategoriaOcorrencia.values());
            return "ocorrencias/formulario";
        }

        Ocorrencia ocorrencia = new Ocorrencia();

        ocorrencia.setDescricao(ocorrenciaForm.getDescricao());
        ocorrencia.setCategoria(ocorrenciaForm.getCategoria());
        ocorrencia.setLatitude(ocorrenciaForm.getLatitude());
        ocorrencia.setLongitude(ocorrenciaForm.getLongitude());

        Ocorrencia registrada = ocorrenciaService.registrarOcorrencia(ocorrencia);

        redirectAttributes.addFlashAttribute(
                "sucesso",
                "Ocorrência registrada com sucesso!"
        );

        return "redirect:/web/ocorrencias/" + registrada.getId();
    }

    @GetMapping("/{id}")
    public String detalhar(
            @PathVariable Long id,
            Model model,
            Authentication authentication) {

        return ocorrenciaService.buscarPorId(id)
                .map(ocorrencia -> {

                    model.addAttribute(
                            "ocorrencia",
                            new OcorrenciaResponseDTO(ocorrencia)
                    );

                    model.addAttribute(
                            "historico",
                            ocorrenciaService.listarHistoricoPorOcorrencia(id)
                    );

                    model.addAttribute(
                            "statusDisponiveis",
                            StatusOcorrencia.values()
                    );

                    boolean ehFuncionario = authentication.getAuthorities()
                            .stream()
                            .anyMatch(autoridade ->
                                    autoridade.getAuthority()
                                            .equals("ROLE_FUNCIONARIO")
                            );

                    model.addAttribute("podeAtualizarStatus", ehFuncionario);

                    return "ocorrencias/detalhe";
                })
                .orElse("redirect:/web/ocorrencias");
    }

    @PostMapping("/{id}/status")
    public String atualizarStatus(
            @PathVariable Long id,
            @RequestParam StatusOcorrencia novoStatus,
            RedirectAttributes redirectAttributes) {

        try {

            if (ocorrenciaService.atualizarStatus(id, novoStatus).isEmpty()) {

                redirectAttributes.addFlashAttribute(
                        "erro",
                        "Ocorrência não encontrada."
                );

                return "redirect:/web/ocorrencias";
            }

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Status da ocorrência atualizado com sucesso."
            );

        } catch (OcorrenciaEncerradaException exception) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    exception.getMessage()
            );
        }

        return "redirect:/web/ocorrencias/" + id;
    }
}