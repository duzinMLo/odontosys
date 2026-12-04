package br.com.odontosys.repository;
import br.com.odontosys.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByCpf(String cpf);
    boolean existsByCpf(String cpf);
    List<Paciente> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
    List<Paciente> findAllByOrderByNomeAsc();
    boolean existsByCpfAndIdNot(String cpf, Long id);
}
