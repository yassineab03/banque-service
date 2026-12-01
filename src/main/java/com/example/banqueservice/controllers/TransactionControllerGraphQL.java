package com.example.banqueservice.controllers;

import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.entities.Transaction;
import com.example.banqueservice.entities.TypeTransaction;
import com.example.banqueservice.repositories.CompteRepository;
import com.example.banqueservice.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Controller
@RequiredArgsConstructor
public class TransactionControllerGraphQL {
    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    @MutationMapping
    @Transactional
    public Transaction addTransaction(@Argument("transaction") TransactionRequest transaction) {
        if (!Double.isFinite(transaction.montant()) || transaction.montant() <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif.");
        }
        LocalDate date = LocalDate.parse(transaction.date().replace('/', '-'));
        Compte compte = compteRepository.findByIdForUpdate(transaction.compteId())
                .orElseThrow(() -> compteIntrouvable(transaction.compteId()));
        double variation = transaction.type() == TypeTransaction.DEPOT
                ? transaction.montant() : -transaction.montant();
        double solde = compte.getSolde() + variation;
        if (!Double.isFinite(solde)) {
            throw new IllegalArgumentException("Le solde calculé dépasse les limites autorisées.");
        }
        compte.setSolde(solde);
        return transactionRepository.save(new Transaction(transaction.montant(), date, transaction.type(), compte));
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument("id") Long id) {
        if (!compteRepository.existsById(id)) {
            throw compteIntrouvable(id);
        }
        return transactionRepository.findByCompteId(id);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = 0;
        double sumDepots = 0.0;
        double sumRetraits = 0.0;
        for (var stats : transactionRepository.statistiquesParType()) {
            count += stats.getNombre();
            switch (stats.getType()) {
                case DEPOT -> sumDepots = stats.getTotal();
                case RETRAIT -> sumRetraits = stats.getTotal();
            }
        }
        return Map.of("count", Math.toIntExact(count), "sumDepots", sumDepots, "sumRetraits", sumRetraits);
    }

    @SchemaMapping(typeName = "Transaction", field = "date")
    public String date(Transaction transaction) {
        return transaction.getDate().toString();
    }

    private NoSuchElementException compteIntrouvable(Long id) {
        return new NoSuchElementException("Compte %s not found".formatted(id));
    }

    public record TransactionRequest(Long compteId, double montant, String date, TypeTransaction type) {
    }
}
