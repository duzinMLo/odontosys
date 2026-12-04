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
public class ClinicaController {
private final EvolucaoClinicaService evolucoes;private final PacienteService pacientes;
public ClinicaController(EvolucaoClinicaService e,PacienteService p){evolucoes=e;pacientes=p;}
@GetMapping("/clinica/pacientes/{id}/historico") public String historico(@PathVariable Long id,Authentication a,Model m){m.addAttribute("p",pacientes.buscar(id));m.addAttribute("evolucoes",evolucoes.historico(id,a.getName()));return "historico";}
@PostMapping("/clinica/consultas/{id}/evolucoes") public String registrar(@PathVariable Long id,@RequestParam String texto,Authentication a,RedirectAttributes r){try{evolucoes.registrar(id,a.getName(),texto);r.addFlashAttribute("sucesso","Evolução registrada.");}catch(RegraNegocioException e){r.addFlashAttribute("erro",e.getMessage());}return "redirect:/agenda/"+id;}

}
