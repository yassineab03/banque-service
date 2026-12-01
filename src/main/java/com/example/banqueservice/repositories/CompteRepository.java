package com.example.banqueservice.repositories;

import com.example.banqueservice.entities.Compte;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CompteRepository extends JpaRepository<Compte, Long> {
    @Query("select coalesce(sum(c.solde), 0.0) from Compte c")
    double sumSoldes();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compte c where c.id = :id")
    Optional<Compte> findByIdForUpdate(@Param("id") Long id);
}
