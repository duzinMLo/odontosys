package br.com.odontosys;
import br.com.odontosys.model.*;
import br.com.odontosys.repository.*;
import br.com.odontosys.service.*;
import br.com.odontosys.exception.RegraNegocioException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.*;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("test")
class RegrasNegocioTest {
 @Autowired PacienteService pacientes; @Autowired DentistaService dentistas; @Autowired ConsultaService agenda; @Autowired UsuarioService usuarios;
 @Autowired UsuarioRepository ur; @Autowired DentistaRepository dr; @Autowired PacienteRepository pr; @Autowired ConsultaRepository cr; @Autowired EvolucaoClinicaRepository er; @Autowired PasswordEncoder encoder;
 @BeforeEach void limpar(){er.deleteAll();cr.deleteAll();dr.deleteAll();ur.deleteAll();pr.deleteAll();}
 Paciente paciente(){return pacientes.cadastrar("Paciente teste","52998224725",LocalDate.of(2000,1,1),"00000000000",null);}
 Dentista dentista(){return dentistas.cadastrar("Dentista teste","CRO-TESTE","teste@example.invalid","SenhaTeste123");}
 LocalDateTime horario(){LocalDate d=LocalDate.now().plusDays(1);while(d.getDayOfWeek().getValue()>5)d=d.plusDays(1);return d.atTime(9,0);}
 @Test void cadastroHashEInativacao(){Dentista d=dentista();assertThat(encoder.matches("SenhaTeste123",ur.findByEmail("teste@example.invalid").orElseThrow().getSenhaHash())).isTrue();assertThat(usuarios.ativo("teste@example.invalid")).isTrue();dentistas.alterarSituacao(d.getId(),false);assertThat(usuarios.ativo("teste@example.invalid")).isFalse();dentistas.alterarSituacao(d.getId(),true);assertThat(usuarios.ativo("teste@example.invalid")).isTrue();}
 @Test void editaPaciente(){Paciente p=paciente();pacientes.editar(p.getId(),"Nome atualizado",p.getCpf(),p.getDataNascimento(),p.getTelefone(),null);assertThat(pacientes.buscar(p.getId()).getNome()).isEqualTo("Nome atualizado");}
 @Test void agendaConflitoEReagendamento(){Paciente p=paciente();Dentista d=dentista();LocalDateTime h=horario();Consulta c=agenda.agendar(p.getId(),d.getId(),h);assertThatThrownBy(()->agenda.agendar(p.getId(),d.getId(),h)).isInstanceOf(RegraNegocioException.class);agenda.reagendar(c.getId(),h.plusMinutes(30));agenda.agendar(p.getId(),d.getId(),h);assertThat(agenda.listarDoDentista(d.getId())).hasSize(2);}
 @Test void bloqueiaInativacaoELiberaCancelamento(){Paciente p=paciente();Dentista d=dentista();Consulta c=agenda.agendar(p.getId(),d.getId(),horario());assertThatThrownBy(()->dentistas.alterarSituacao(d.getId(),false)).isInstanceOf(RegraNegocioException.class);agenda.cancelar(c.getId());assertThat(agenda.buscar(c.getId()).getStatus()).isEqualTo(StatusConsulta.CANCELADA);dentistas.alterarSituacao(d.getId(),false);assertThatThrownBy(()->agenda.agendar(p.getId(),d.getId(),horario())).isInstanceOf(RegraNegocioException.class);}
 @Test void rejeitaHorarioInvalido(){Paciente p=paciente();Dentista d=dentista();assertThatThrownBy(()->agenda.agendar(p.getId(),d.getId(),horario().plusMinutes(5))).isInstanceOf(RegraNegocioException.class);}
}
