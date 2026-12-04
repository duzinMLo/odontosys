package br.com.odontosys.service;
import br.com.odontosys.model.Paciente;
import br.com.odontosys.repository.PacienteRepository;
import br.com.odontosys.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
@Service
public class PacienteService {
    private final PacienteRepository repository;
    public PacienteService(PacienteRepository repository) { this.repository = repository; }
    @Transactional
    public Paciente cadastrar(String nome, String cpf, LocalDate nascimento, String telefone, String email) {
        String normalizado = normalizarCpf(cpf);
        validar(nome,nascimento,telefone,email);
        if (repository.existsByCpf(normalizado)) throw new RegraNegocioException("CPF já cadastrado.");
        return repository.saveAndFlush(new Paciente(nome.trim(), normalizado, nascimento, telefone.trim(), limparEmail(email)));
    }
    @Transactional(readOnly=true)
    public Optional<Paciente> buscarPorCpf(String cpf) { return repository.findByCpf(normalizarCpf(cpf)); }
    @Transactional(readOnly=true)
    public List<Paciente> buscarPorNome(String nome) { return repository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome == null ? "" : nome.trim()); }
    @Transactional(readOnly=true) public List<Paciente> listar() {return repository.findAllByOrderByNomeAsc();}
    @Transactional(readOnly=true) public Paciente buscar(Long id) {return repository.findById(id).orElseThrow(() -> new RegraNegocioException("Paciente não encontrado."));}
    @Transactional public Paciente editar(Long id,String nome,String cpf,LocalDate nascimento,String telefone,String email) {
        Paciente p=buscar(id); String n=normalizarCpf(cpf); validar(nome,nascimento,telefone,email);
        if(repository.existsByCpfAndIdNot(n,id)) throw new RegraNegocioException("CPF já cadastrado.");
        p.setNome(nome.trim());p.setCpf(n);p.setDataNascimento(nascimento);p.setTelefone(telefone.trim());p.setEmail(limparEmail(email));return repository.saveAndFlush(p);
    }
    private String limparEmail(String email){return email==null || email.isBlank()?null:email.trim();}
    private void validar(String nome,LocalDate nascimento,String telefone,String email){
        if(nome==null || nome.isBlank() || nome.trim().length()>150 || telefone==null || telefone.isBlank() || telefone.trim().length()>20 || nascimento==null || nascimento.isAfter(LocalDate.now()) || (limparEmail(email)!=null && (email.trim().length()>150 || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")))) throw new RegraNegocioException("Dados cadastrais inválidos.");
    }
    private String normalizarCpf(String cpf) {
        String n = cpf == null ? "" : cpf.replaceAll("[.\\-\\s]", "");
        if (!n.matches("[0-9]{11}") || n.chars().distinct().count() == 1) throw new RegraNegocioException("CPF inválido.");
        for (int tamanho = 9; tamanho <= 10; tamanho++) {
            int soma = 0;
            for (int i=0; i<tamanho; i++) soma += (n.charAt(i)-'0')*(tamanho+1-i);
            int digito = (soma*10)%11; if (digito == 10) digito = 0;
            if (digito != n.charAt(tamanho)-'0') throw new RegraNegocioException("CPF inválido.");
        }
        return n;
    }
}
