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
public class ConsultaController {
private final ConsultaService consultas; private final PacienteService pacientes; private final DentistaService dentistas; private final UsuarioService usuarios;
public ConsultaController(ConsultaService c,PacienteService p,DentistaService d,UsuarioService u){consultas=c;pacientes=p;dentistas=d;usuarios=u;}
private boolean recepcao(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_RECEPCIONISTA"));}
@GetMapping("/agenda") public String agenda(Authentication a,Model m){m.addAttribute("consultas",recepcao(a)?consultas.listar():consultas.listarDoDentista(usuarios.dentistaId(a.getName())));return "agenda";}
@GetMapping("/agenda/{id}") public String detalhe(@PathVariable Long id,Authentication a,Model m){m.addAttribute("c",recepcao(a)?consultas.buscar(id):consultas.buscarDoDentista(id,usuarios.dentistaId(a.getName())));m.addAttribute("agora",LocalDateTime.now());return "consulta-detalhe";}
@GetMapping("/recepcao/agenda/novo") public String novo(Model m){m.addAttribute("pacientes",pacientes.listar());m.addAttribute("dentistas",dentistas.listarAtivos());return "consulta-form";}
@PostMapping("/recepcao/agenda") public String agendar(@RequestParam Long pacienteId,@RequestParam Long dentistaId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime horario,RedirectAttributes r){try{Consulta c=consultas.agendar(pacienteId,dentistaId,horario);r.addFlashAttribute("sucesso","Consulta agendada.");return "redirect:/agenda/"+c.getId();}catch(RegraNegocioException | DataIntegrityViolationException e){r.addFlashAttribute("erro",e instanceof RegraNegocioException?e.getMessage():"Conflito de horário ou dados inválidos.");return "redirect:/recepcao/agenda/novo";}}
@PostMapping("/recepcao/agenda/{id}/reagendar") public String reagendar(@PathVariable Long id,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime horario,RedirectAttributes r){try{consultas.reagendar(id,horario);r.addFlashAttribute("sucesso","Consulta reagendada.");}catch(RegraNegocioException | DataIntegrityViolationException e){r.addFlashAttribute("erro",e instanceof RegraNegocioException?e.getMessage():"Conflito de horário.");}return "redirect:/agenda/"+id;}
@PostMapping("/recepcao/agenda/{id}/cancelar") public String cancelar(@PathVariable Long id,RedirectAttributes r){try{consultas.cancelar(id);r.addFlashAttribute("sucesso","Consulta cancelada.");}catch(RegraNegocioException e){r.addFlashAttribute("erro",e.getMessage());}return "redirect:/agenda/"+id;}

}
