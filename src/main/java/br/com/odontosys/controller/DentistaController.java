package br.com.odontosys.controller;
import br.com.odontosys.model.*;
import br.com.odontosys.service.*;
import br.com.odontosys.exception.RegraNegocioException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.*;
import java.util.*;

@Controller
public class DentistaController {
private final DentistaService dentistas;
public DentistaController(DentistaService d){dentistas=d;}
@GetMapping("/recepcao/dentistas") public String listar(Model m){m.addAttribute("dentistas",dentistas.listar());return "dentistas";}
@GetMapping("/recepcao/dentistas/novo") public String novo(){return "dentista-form";}
@PostMapping("/recepcao/dentistas") public String salvar(@RequestParam String nome,@RequestParam String cro,@RequestParam String email,@RequestParam String senha,RedirectAttributes r){try{dentistas.cadastrar(nome,cro,email,senha);r.addFlashAttribute("sucesso","Dentista cadastrado.");return "redirect:/recepcao/dentistas";}catch(RegraNegocioException | DataIntegrityViolationException e){r.addFlashAttribute("erro",e instanceof RegraNegocioException?e.getMessage():"Dados duplicados ou inválidos.");return "redirect:/recepcao/dentistas/novo";}}
@PostMapping("/recepcao/dentistas/{id}/situacao") public String situacao(@PathVariable Long id,@RequestParam boolean ativo,RedirectAttributes r){try{dentistas.alterarSituacao(id,ativo);r.addFlashAttribute("sucesso","Situação atualizada.");}catch(RegraNegocioException e){r.addFlashAttribute("erro",e.getMessage());}return "redirect:/recepcao/dentistas";}

}
