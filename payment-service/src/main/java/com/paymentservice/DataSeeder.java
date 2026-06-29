package com.paymentservice;

import com.paymentservice.model.Facture;
import com.paymentservice.repository.FactureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final FactureRepository factureRepository;

    @Override
    public void run(String... args) throws Exception {
        List<Facture> factures = new ArrayList<>();

        // Générer des factures pour 10 wallets
        for (int i = 1; i <= 10; i++) {
            String walletCode = String.format("WLT-%07d", i);

            // 3 factures ISM par wallet
            for (int j = 1; j <= 3; j++) {
                factures.add(new Facture(
                        null,
                        "FAC-ISM-" + i + "-" + j,
                        walletCode,
                        "ISM",
                        5000.0,
                        false,
                        LocalDate.now(),
                        null));
            }

            // 2 factures WOYAFAL par wallet
            for (int j = 1; j <= 2; j++) {
                factures.add(new Facture(
                        null,
                        "FAC-WOYAFAL-" + i + "-" + j,
                        walletCode,
                        "WOYAFAL",
                        15000.0,
                        false,
                        LocalDate.now(),
                        null));
            }
        }

        factureRepository.saveAll(factures);
        System.out.println("DataSeeder : " + factures.size() + " factures générées !");
    }
}