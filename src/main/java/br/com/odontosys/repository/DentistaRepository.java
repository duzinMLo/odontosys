package br.com.odontosys.repository;
import br.com.odontosys.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface DentistaRepository extends JpaRepository<Dentista, Long> {
    Optional<Dentista> findByUsuarioEmail(String email);
    boolean existsByCro(String cro);
}
