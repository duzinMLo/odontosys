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
public class PacienteController {
private final PacienteService pacientes;
public PacienteController(PacienteService p){pacientes=p;}
@GetMapping("/pacientes") public String listar(@RequestParam(defaultValue="") String q, @RequestParam(defaultValue="nome") String tipo, Model m){
 m.addAttribute("q",q);m.addAttribute("tipo",tipo);
 try {m.addAttribute("pacientes",q.isBlank()?pacientes.listar():tipo.equals("cpf")?pacientes.buscarPorCpf(q).stream().toList():pacientes.buscarPorNome(q));}
 catch(RegraNegocioException e){m.addAttribute("erro",e.getMessage());m.addAttribute("pacientes",List.of());}return "pacientes";}
@GetMapping("/pacientes/{id}") public String detalhe(@PathVariable Long id,Model m){m.addAttribute("p",pacientes.buscar(id));return "paciente-detalhe";}
@GetMapping("/recepcao/pacientes/novo") public String novo(Model m){m.addAttribute("p",new Paciente("","",null,"",""));return "paciente-form";}
@GetMapping("/recepcao/pacientes/{id}/editar") public String editar(@PathVariable Long id,Model m){m.addAttribute("p",pacientes.buscar(id));return "paciente-form";}
@PostMapping({"/recepcao/pacientes","/recepcao/pacientes/{id}"}) public String salvar(@PathVariable(required=false) Long id,@RequestParam String nome,@RequestParam String cpf,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate nascimento,@RequestParam String telefone,@RequestParam(defaultValue="") String email,RedirectAttributes r){
 try{Paciente p=id==null?pacientes.cadastrar(nome,cpf,nascimento,telefone,email):pacientes.editar(id,nome,cpf,nascimento,telefone,email);r.addFlashAttribute("sucesso","Paciente salvo.");return "redirect:/pacientes/"+p.getId();}
 catch(RegraNegocioException | DataIntegrityViolationException e){r.addFlashAttribute("erro",e instanceof RegraNegocioException?e.getMessage():"Dados duplicados ou inválidos.");return id==null?"redirect:/recepcao/pacientes/novo":"redirect:/recepcao/pacientes/"+id+"/editar";}}

}
