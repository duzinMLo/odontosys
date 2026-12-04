package br.com.odontosys;
import br.com.odontosys.model.*;
import br.com.odontosys.repository.*;
import br.com.odontosys.service.*;
import br.com.odontosys.exception.RegraNegocioException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.*;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("test")
class PersistenciaTest {
    @Autowired PacienteService pacientes;
    @Autowired UsuarioRepository usuarios;
    @Autowired DentistaRepository dentistas;
    @Autowired ConsultaRepository consultas;
    @Autowired EvolucaoClinicaRepository evolucoes;
    @Autowired EvolucaoClinicaService clinica;
    @Autowired TransactionTemplate tx;
    @BeforeEach void limpar() { evolucoes.deleteAll(); consultas.deleteAll(); dentistas.deleteAll(); usuarios.deleteAll(); pacientesRepo.deleteAll(); }
    @Autowired PacienteRepository pacientesRepo;
    Paciente paciente() { return pacientes.cadastrar("Paciente Fictício", "529.982.247-25", LocalDate.of(2000,1,1), "00000000000", null); }
    Dentista dentista(String email, String cro) { return dentistas.save(new Dentista(usuarios.save(new Usuario(email,"HASH-FICTICIO-SEM-LOGIN",Perfil.DENTISTA)),"Dentista Fictício",cro,true)); }
    @Test void cadastraEPesquisaPaciente() {
        Paciente p=paciente();
        assertThat(p.getId()).isNotNull();
        assertThat(pacientes.buscarPorCpf("52998224725")).isPresent();
        assertThat(pacientes.buscarPorNome("fictício")).hasSize(1);
    }
    @Test void rejeitaCpfDuplicadoEInvalido() {
        paciente();
        assertThatThrownBy(this::paciente).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> pacientes.cadastrar("Teste","11111111111",LocalDate.of(2000,1,1),"00000000000",null)).isInstanceOf(RegraNegocioException.class);
        assertThat(pacientesRepo.count()).isEqualTo(1);
    }
    @Test void primeiraEvolucaoFinalizaEComplementarPreservaHistorico() {
        Paciente p=paciente(); Dentista d=dentista("dentista@example.invalid","CRO-TESTE");
        Consulta c=consultas.save(new Consulta(p,d,LocalDateTime.now().minusHours(1),StatusConsulta.AGENDADA));
        clinica.registrar(c.getId(),"dentista@example.invalid","Primeiro registro fictício");
        clinica.registrar(c.getId(),"dentista@example.invalid","Complemento fictício");
        assertThat(consultas.findById(c.getId()).orElseThrow().getStatus()).isEqualTo(StatusConsulta.REALIZADA);
        assertThat(evolucoes.buscarHistorico(p.getId())).hasSize(2);
    }
    @Test void rejeitaConsultaCanceladaFuturaEOutroDentista() {
        Paciente p=paciente(); Dentista d=dentista("dentista@example.invalid","CRO-TESTE");
        dentista("outro@example.invalid","CRO-OUTRO");
        Consulta cancelada=consultas.save(new Consulta(p,d,LocalDateTime.now().minusHours(1),StatusConsulta.CANCELADA));
        Consulta futura=consultas.save(new Consulta(p,d,LocalDateTime.now().plusHours(1),StatusConsulta.AGENDADA));
        Consulta passada=consultas.save(new Consulta(p,d,LocalDateTime.now().minusHours(2),StatusConsulta.AGENDADA));
        assertThatThrownBy(() -> clinica.registrar(cancelada.getId(),"dentista@example.invalid","Teste")).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> clinica.registrar(futura.getId(),"dentista@example.invalid","Teste")).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> clinica.registrar(passada.getId(),"outro@example.invalid","Teste")).isInstanceOf(RegraNegocioException.class);
        assertThat(evolucoes.count()).isZero();
    }
    @Test void rollbackReverteEvolucaoEStatus() {
        Paciente p=paciente(); Dentista d=dentista("dentista@example.invalid","CRO-TESTE");
        Consulta c=consultas.save(new Consulta(p,d,LocalDateTime.now().minusHours(1),StatusConsulta.AGENDADA));
        assertThatThrownBy(() -> tx.executeWithoutResult(s -> {
            clinica.registrar(c.getId(),"dentista@example.invalid","Registro a reverter");
            evolucoes.flush();
            throw new IllegalStateException("Falha simulada após persistência");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(evolucoes.countByConsultaId(c.getId())).isZero();
        assertThat(consultas.findById(c.getId()).orElseThrow().getStatus()).isEqualTo(StatusConsulta.AGENDADA);
    }
}
