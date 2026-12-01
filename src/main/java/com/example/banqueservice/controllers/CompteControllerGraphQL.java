package com.example.banqueservice.controllers;

import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.entities.TypeCompte;
import com.example.banqueservice.repositories.CompteRepository;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {
    private final CompteRepository compteRepository;

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument("id") Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant du compte est requis.");
        }
        return compteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Compte %s not found".formatted(id)));
    }

    @MutationMapping
    public Compte saveCompte(@Argument("compte") CompteRequest compte) {
        if (compte == null) {
            throw new IllegalArgumentException("Le compte est requis.");
        }
        double solde = compte.solde() == null ? 0.0 : compte.solde();
        Date dateCreation = compte.dateCreation() == null ? null
                : Date.valueOf(LocalDate.parse(compte.dateCreation().replace('/', '-')));
        return compteRepository.save(new Compte(null, solde, dateCreation, compte.type()));
    }

    @SchemaMapping(typeName = "Compte", field = "dateCreation")
    public String dateCreation(Compte compte) {
        return compte.getDateCreation() == null ? null
                : new SimpleDateFormat("yyyy-MM-dd").format(compte.getDateCreation());
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        int count = Math.toIntExact(compteRepository.count());
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0.0;
        return Map.of("count", count, "sum", sum, "average", average);
    }

    public record CompteRequest(Double solde, String dateCreation, TypeCompte type) {
    }
}
