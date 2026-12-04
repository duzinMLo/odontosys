package br.com.odontosys.repository;
import br.com.odontosys.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Consulta c where c.id = :id")
    Optional<Consulta> buscarParaAtualizar(@Param("id") Long id);
}
