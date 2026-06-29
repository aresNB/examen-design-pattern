package com.paymentservice.service;

import com.paymentservice.model.Facture;
import com.paymentservice.repository.FactureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FactureService {

    private final FactureRepository factureRepository;

    // Factures impayées du mois en cours
    public List<Facture> getFacturesImPayeesDuMois(String walletCode, String unite) {
        if (unite != null && !unite.isEmpty()) {
            return factureRepository.findByWalletCodeAndServiceNameAndPayeeFalse(walletCode, unite);
        }
        return factureRepository.findByWalletCodeAndPayeeFalse(walletCode);
    }

    // Factures impayées sur une période
    public List<Facture> getFacturesSurPeriode(String walletCode, LocalDate debut, LocalDate fin) {
        return factureRepository.findByWalletCodeAndPayeeFalseAndDateFactureBetween(walletCode, debut, fin);
    }

    // Payer des factures spécifiques
    public List<Facture> payerFactures(List<String> references) {
        List<Facture> factures = factureRepository.findByReferenceIn(references);
        factures.forEach(f -> {
            f.setPayee(true);
            f.setDatePaiement(LocalDate.now());
        });
        return factureRepository.saveAll(factures);
    }

    // Payer toutes les factures du mois d'un service
    public List<Facture> payerFacturesDuMois(String walletCode, String serviceName) {
        List<Facture> factures = factureRepository
                .findByWalletCodeAndServiceNameAndPayeeFalse(walletCode, serviceName);
        factures.forEach(f -> {
            f.setPayee(true);
            f.setDatePaiement(LocalDate.now());
        });
        return factureRepository.saveAll(factures);
    }
}