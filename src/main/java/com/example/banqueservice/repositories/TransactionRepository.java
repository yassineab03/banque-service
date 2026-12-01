package com.example.banqueservice.repositories;

import com.example.banqueservice.entities.Transaction;
import com.example.banqueservice.entities.TypeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByCompteId(Long compteId);

    @Query("""
            select t.type as type, count(t) as nombre, sum(t.montant) as total
            from Transaction t
            group by t.type
            """)
    List<StatistiquesParType> statistiquesParType();

    interface StatistiquesParType {
        TypeTransaction getType();
        long getNombre();
        double getTotal();
    }
}
