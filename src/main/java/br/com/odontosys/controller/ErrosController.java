package br.com.odontosys.controller;
import br.com.odontosys.exception.RegraNegocioException;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
@ControllerAdvice
public class ErrosController {
 @ExceptionHandler(RegraNegocioException.class) @ResponseStatus(HttpStatus.BAD_REQUEST) public String regra(RegraNegocioException e,Model m){m.addAttribute("erro",e.getMessage());return "falha";}
 @ExceptionHandler({MethodArgumentTypeMismatchException.class,MissingServletRequestParameterException.class}) @ResponseStatus(HttpStatus.BAD_REQUEST) public String dados(Model m){m.addAttribute("erro","Confira os dados informados.");return "falha";}
}
