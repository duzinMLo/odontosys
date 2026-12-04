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
    boolean existsByDentistaIdAndDataHoraAndStatus(Long dentistaId, java.time.LocalDateTime dataHora, StatusConsulta status);
    boolean existsByDentistaIdAndDataHoraAndStatusAndIdNot(Long dentistaId, java.time.LocalDateTime dataHora, StatusConsulta status, Long id);
    boolean existsByDentistaIdAndStatusAndDataHoraAfter(Long dentistaId, StatusConsulta status, java.time.LocalDateTime agora);
    @EntityGraph(attributePaths={"paciente", "dentista"})
    List<Consulta> findAllByOrderByDataHoraAscIdAsc();
    @EntityGraph(attributePaths={"paciente", "dentista"})
    List<Consulta> findByDentistaIdOrderByDataHoraAscIdAsc(Long dentistaId);
    @EntityGraph(attributePaths={"paciente", "dentista"})
    @Query("select c from Consulta c where c.id = :id")
    Optional<Consulta> buscarDetalhes(@Param("id") Long id);
    @Query("select c.dentista.id from Consulta c where c.id = :id")
    Optional<Long> buscarDentistaId(@Param("id") Long id);
}
