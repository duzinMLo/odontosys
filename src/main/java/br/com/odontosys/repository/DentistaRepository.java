package br.com.odontosys.repository;
import br.com.odontosys.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface DentistaRepository extends JpaRepository<Dentista, Long> {
    Optional<Dentista> findByUsuarioEmail(String email);
    boolean existsByCro(String cro);
    Optional<Dentista> findByUsuarioId(Long usuarioId);
    @EntityGraph(attributePaths={"usuario"})
    List<Dentista> findAllByOrderByNomeAsc();
    List<Dentista> findByAtivoTrueOrderByNomeAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Dentista d where d.id = :id")
    Optional<Dentista> buscarParaAtualizar(@Param("id") Long id);
    @Query("select d.id from Dentista d where lower(d.usuario.email) = lower(:email)")
    Optional<Long> buscarIdPorEmail(@Param("email") String email);
}
