package com.badwallet.controller;

import com.badwallet.dto.*;
import com.badwallet.model.Transaction;
import com.badwallet.model.Wallet;
import com.badwallet.service.SeederService;
import com.badwallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;
    private final SeederService seederService;

    // 1.1 Seeder la base de données
    @PostMapping("/seed")
    public ResponseEntity<String> seed(
            @RequestParam(defaultValue = "10") int numWallets,
            @RequestParam(defaultValue = "100") int eventsPerWallet) {
        return ResponseEntity.ok(seederService.seed(numWallets, eventsPerWallet));
    }

    // 1.2 Créer un portefeuille
    @PostMapping
    public ResponseEntity<Wallet> createWallet(@RequestBody WalletRequest request) {
        return ResponseEntity.ok(walletService.createWallet(request));
    }

    // 1.3 Lister tous les portefeuilles (paginé)
    @GetMapping
    public ResponseEntity<Page<Wallet>> getAllWallets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(walletService.getAllWallets(PageRequest.of(page, size)));
    }

    // 1.4 Consulter un portefeuille par téléphone
    @GetMapping("/{phoneNumber}")
    public ResponseEntity<Wallet> getWalletByPhone(@PathVariable String phoneNumber) {
        return ResponseEntity.ok(walletService.getWalletByPhone(phoneNumber));
    }

    // 1.5 Consulter uniquement le solde
    @GetMapping("/{phoneNumber}/balance")
    public ResponseEntity<Double> getBalance(@PathVariable String phoneNumber) {
        return ResponseEntity.ok(walletService.getBalance(phoneNumber));
    }

    // 1.6 Effectuer un dépôt
    @PostMapping("/{id}/deposit")
    public ResponseEntity<Wallet> deposit(@PathVariable Long id, @RequestBody DepotRequest request) {
        return ResponseEntity.ok(walletService.deposit(id, request));
    }

    // 1.7 Effectuer un retrait
    @PostMapping("/withdraw")
    public ResponseEntity<Wallet> withdraw(@RequestBody RetraitRequest request) {
        return ResponseEntity.ok(walletService.withdraw(request));
    }

    // 1.8 Effectuer un transfert
    @PostMapping("/transfer")
    public ResponseEntity<Wallet> transfer(@RequestBody TransfertRequest request) {
        return ResponseEntity.ok(walletService.transfer(request));
    }

    // 1.9 Payer une facture du mois en cours
    @PostMapping("/pay")
    public ResponseEntity<Object> payFacture(@RequestBody PaiementRequest request) {
        return ResponseEntity.ok(walletService.payFacture(request));
    }

    // 1.10 Payer des factures spécifiques
    @PostMapping("/pay-factures")
    public ResponseEntity<Object> payFactures(@RequestBody PaiementRequest request) {
        return ResponseEntity.ok(walletService.payFactures(request));
    }

    // 1.11 Historique des transactions
    @GetMapping("/{phoneNumber}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String phoneNumber) {
        return ResponseEntity.ok(walletService.getTransactions(phoneNumber));
    }
}