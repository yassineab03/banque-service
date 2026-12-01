package com.example.banqueservice;

import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.entities.TypeCompte;
import com.example.banqueservice.repositories.CompteRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.sql.Date;
import java.util.List;

@SpringBootApplication
public class BanqueServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BanqueServiceApplication.class, args);
    }

    @Bean
    ApplicationRunner initialiserComptes(CompteRepository compteRepository) {
        return args -> {
            if (compteRepository.count() == 0) {
                compteRepository.saveAll(List.of(
                        new Compte(null, 1500.0, Date.valueOf("2024-11-18"), TypeCompte.COURANT),
                        new Compte(null, 3200.0, Date.valueOf("2024-11-20"), TypeCompte.EPARGNE),
                        new Compte(null, 800.0, Date.valueOf("2024-12-03"), TypeCompte.COURANT),
                        new Compte(null, 4500.0, Date.valueOf("2024-12-10"), TypeCompte.EPARGNE)
                ));
            }
        };
    }
}
