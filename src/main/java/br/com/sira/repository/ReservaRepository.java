package br.com.sira.repository;

import br.com.sira.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByDataAndStatus(LocalDate data, String status);

    List<Reserva> findByDataOrderByInicioAsc(LocalDate data);

    List<Reserva> findBySalaIdAndDataAndStatus(Long salaId, LocalDate data, String status);

    List<Reserva> findAllByOrderByDataAscInicioAsc();

    @Query("select case when count(r) > 0 then true else false end from Reserva r " +
           "where r.sala.id = :salaId and r.status = :status " +
           "and (r.data > :hoje or (r.data = :hoje and r.fim > :horarioAtual))")
    boolean existeReservaFuturaOuEmAndamento(
        @Param("salaId") Long salaId,
        @Param("hoje") LocalDate hoje,
        @Param("horarioAtual") LocalTime horarioAtual,
        @Param("status") String status
    );

    List<Reserva> findByUsuarioEmailOrderByDataAscInicioAsc(String email);
}
