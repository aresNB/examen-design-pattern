package com.paymentservice.repository;

import com.paymentservice.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {

    // Toutes les factures impayées d'un wallet
    List<Facture> findByWalletCodeAndPayeeFalse(String walletCode);

    // Factures impayées d'un wallet filtrées par service (ex: WOYAFAL)
    List<Facture> findByWalletCodeAndServiceNameAndPayeeFalse(String walletCode, String serviceName);

    // Factures impayées sur une période
    List<Facture> findByWalletCodeAndPayeeFalseAndDateFactureBetween(String walletCode, LocalDate debut, LocalDate fin);

    // Factures par référence
    List<Facture> findByReferenceIn(List<String> references);
}