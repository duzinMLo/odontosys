package br.com.odontosys.repository;
import br.com.odontosys.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface EvolucaoClinicaRepository extends JpaRepository<EvolucaoClinica, Long> {
    @Query("select e from EvolucaoClinica e join fetch e.dentista join fetch e.consulta c where c.paciente.id = :pacienteId order by e.dataRegistro desc, e.id desc")
    List<EvolucaoClinica> buscarHistorico(@Param("pacienteId") Long pacienteId);
    long countByConsultaId(Long consultaId);
}
