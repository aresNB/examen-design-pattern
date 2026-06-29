package com.paymentservice.controller;

import com.paymentservice.model.Facture;
import com.paymentservice.service.FactureService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/factures")
@RequiredArgsConstructor
public class FactureController {

    private final FactureService factureService;

    // 2.2 Consulter les factures impayées du mois en cours
    @GetMapping("/{walletCode}/current")
    public ResponseEntity<List<Facture>> getFacturesDuMois(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        return ResponseEntity.ok(factureService.getFacturesImPayeesDuMois(walletCode, unite));
    }

    // 2.4 Consulter les factures impayées sur une période
    @GetMapping("/{walletCode}/periode")
    public ResponseEntity<List<Facture>> getFacturesSurPeriode(
            @PathVariable String walletCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(factureService.getFacturesSurPeriode(walletCode, debut, fin));
    }

    // Payer des factures spécifiques (appelé par badwallet-api)
    @PostMapping("/payer")
    public ResponseEntity<List<Facture>> payerFactures(@RequestBody List<String> references) {
        return ResponseEntity.ok(factureService.payerFactures(references));
    }

    // Payer toutes les factures du mois d'un service (appelé par badwallet-api)
    @PostMapping("/{walletCode}/payer-mois")
    public ResponseEntity<List<Facture>> payerFacturesDuMois(
            @PathVariable String walletCode,
            @RequestParam String serviceName) {
        return ResponseEntity.ok(factureService.payerFacturesDuMois(walletCode, serviceName));
    }
}