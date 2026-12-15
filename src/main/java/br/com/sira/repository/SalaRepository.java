package br.com.sira.repository;

import br.com.sira.model.Sala;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SalaRepository extends JpaRepository<Sala, Long> {

    // Bloqueia a linha da sala durante a criação da reserva.
    // Assim, duas transações não conseguem reservar simultaneamente
    // o mesmo ambiente antes de verificar os conflitos.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Sala s where s.id = :id")
    Optional<Sala> buscarPorIdComBloqueio(@Param("id") Long id);
}
