package br.com.sira.service;

import br.com.sira.model.Reserva;
import br.com.sira.model.Sala;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RegrasReservaTest {

    private final RegrasReserva regras = new RegrasReserva();

    private Sala sala(int capacidade, String tipo, String recursos, String turnos) {
        Sala s = new Sala();
        s.setCapacidade(capacidade);
        s.setTipoAtividade(tipo);
        s.setRecursos(recursos);
        s.setTurnosDisponiveis(turnos);
        return s;
    }

    private Reserva reserva(String inicio, String fim) {
        Reserva r = new Reserva();
        r.setInicio(LocalTime.parse(inicio));
        r.setFim(LocalTime.parse(fim));
        return r;
    }

    @Test
    void normalizaAcentosEEspacos() {
        assertEquals("MANHA", RegrasReserva.normalizar("  manhã "));
        assertEquals("", RegrasReserva.normalizar(null));
    }

    @Test
    void turnoDerivadoDoHorarioDeInicio() {
        assertEquals("MANHÃ", regras.turnoDe(LocalTime.of(8, 0)));
        assertEquals("TARDE", regras.turnoDe(LocalTime.of(12, 0)));
        assertEquals("TARDE", regras.turnoDe(LocalTime.of(17, 59)));
        assertEquals("NOITE", regras.turnoDe(LocalTime.of(18, 0)));
    }

    @Test
    void periodoToucaTodosOsTurnosQueAtravessa() {
        assertEquals(Set.of("MANHA"), regras.turnosDoPeriodo(LocalTime.of(8, 0), LocalTime.of(10, 0)));
        assertEquals(Set.of("MANHA", "TARDE"), regras.turnosDoPeriodo(LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertEquals(Set.of("TARDE"), regras.turnosDoPeriodo(LocalTime.of(12, 0), LocalTime.of(18, 0)));
        assertEquals(Set.of("MANHA", "TARDE", "NOITE"), regras.turnosDoPeriodo(LocalTime.of(8, 0), LocalTime.of(20, 0)));
    }

    @Test
    void salaSoAceitaPeriodoQuandoPermiteTodosOsTurnos() {
        Sala s = sala(30, "AULA", "QUADRO", "MANHÃ,TARDE");
        assertTrue(regras.turnoPermitido(s, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        assertFalse(regras.turnoPermitido(s, LocalTime.of(19, 0), LocalTime.of(21, 0)));
        assertFalse(regras.turnoPermitido(s, LocalTime.of(17, 0), LocalTime.of(19, 0)));
    }

    @Test
    void tipoDeAtividadeExatoOuMultiuso() {
        Sala aula = sala(30, "aula", "", "MANHÃ");
        assertTrue(regras.tipoCompativel(aula, "AULA"));
        assertFalse(regras.tipoCompativel(aula, "EVENTO"));

        Sala multiuso = sala(150, "MULTIUSO", "", "MANHÃ");
        assertTrue(regras.tipoCompativel(multiuso, "EVENTO"));
        assertFalse(regras.tipoExato(multiuso, "EVENTO"));
    }

    @Test
    void listaRecursosFaltantesIgnorandoCaixaEAcento() {
        Sala s = sala(30, "AULA", "QUADRO, projetor", "MANHÃ");
        assertEquals(List.of("SOM"), regras.recursosFaltantes(s, List.of("projetor", "som")));
        assertTrue(regras.recursosFaltantes(s, null).isEmpty());
    }

    @Test
    void detectaConflitoDeHorario() {
        List<Reserva> existentes = List.of(reserva("08:00", "10:00"));
        assertTrue(regras.temConflito(existentes, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertTrue(regras.temConflito(existentes, LocalTime.of(7, 0), LocalTime.of(8, 30)));
        // Horários encostados (fim == início) não são conflito
        assertFalse(regras.temConflito(existentes, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertFalse(regras.temConflito(existentes, LocalTime.of(6, 0), LocalTime.of(8, 0)));
    }

    @Test
    void rejeitaDataPassadaEHorarioInvalido() {
        LocalDate ontem = regras.hoje().minusDays(1);
        assertThrows(IllegalArgumentException.class,
            () -> regras.validarPeriodo(ontem, LocalTime.of(8, 0), LocalTime.of(9, 0)));
        assertThrows(IllegalArgumentException.class,
            () -> regras.validarPeriodo(regras.hoje(), LocalTime.of(9, 0), LocalTime.of(9, 0)));
        assertDoesNotThrow(
            () -> regras.validarPeriodo(regras.hoje().plusDays(1), LocalTime.of(8, 0), LocalTime.of(9, 0)));
    }
}
