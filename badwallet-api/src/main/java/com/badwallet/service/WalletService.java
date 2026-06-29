package com.badwallet.service;

import com.badwallet.dto.*;
import com.badwallet.model.Transaction;
import com.badwallet.model.Wallet;
import com.badwallet.repository.TransactionRepository;
import com.badwallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final RestTemplate restTemplate;

    @Value("${payment.service.url}")
    private String paymentServiceUrl;

    // 1.2 Créer un portefeuille
    public Wallet createWallet(WalletRequest request) {
        if (walletRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Un portefeuille existe déjà avec ce numéro de téléphone");
        }
        if (walletRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Un portefeuille existe déjà avec cet email");
        }
        if (walletRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Un portefeuille existe déjà avec ce code");
        }

        Wallet wallet = new Wallet();
        wallet.setPhoneNumber(request.getPhoneNumber());
        wallet.setEmail(request.getEmail());
        wallet.setCode(request.getCode());
        wallet.setCurrency(request.getCurrency());
        wallet.setBalance(request.getInitialBalance());

        return walletRepository.save(wallet);
    }

    // 1.3 Lister tous les portefeuilles (paginé)
    public Page<Wallet> getAllWallets(Pageable pageable) {
        return walletRepository.findAll(pageable);
    }

    // 1.4 Consulter un portefeuille par téléphone
    public Wallet getWalletByPhone(String phoneNumber) {
        return walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));
    }

    // 1.5 Consulter uniquement le solde
    public Double getBalance(String phoneNumber) {
        return getWalletByPhone(phoneNumber).getBalance();
    }

    // 1.6 Effectuer un dépôt
    public Wallet deposit(Long id, DepotRequest request) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));

        wallet.setBalance(wallet.getBalance() + request.getAmount());
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setType("DEPOT");
        transaction.setMontant(request.getAmount());
        transaction.setFrais(0.0);
        transaction.setDescription("Dépôt via " + request.getPaymentMethod());
        transaction.setDate(LocalDateTime.now());
        transaction.setWallet(wallet);
        transactionRepository.save(transaction);

        return wallet;
    }

    // 1.7 Effectuer un retrait (frais 1% plafonné à 5000 CFA)
    public Wallet withdraw(RetraitRequest request) {
        Wallet wallet = getWalletByPhone(request.getPhoneNumber());

        double frais = Math.min(request.getAmount() * 0.01, 5000);
        double totalADeduire = request.getAmount() + frais;

        if (wallet.getBalance() < totalADeduire) {
            throw new RuntimeException("Solde insuffisant");
        }

        wallet.setBalance(wallet.getBalance() - totalADeduire);
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setType("RETRAIT");
        transaction.setMontant(request.getAmount());
        transaction.setFrais(frais);
        transaction.setDescription("Retrait avec frais de " + frais + " CFA");
        transaction.setDate(LocalDateTime.now());
        transaction.setWallet(wallet);
        transactionRepository.save(transaction);

        return wallet;
    }

    // 1.8 Effectuer un transfert
    public Wallet transfer(TransfertRequest request) {
        Wallet sender = getWalletByPhone(request.getSenderPhone());
        Wallet receiver = getWalletByPhone(request.getReceiverPhone());

        if (sender.getBalance() < request.getAmount()) {
            throw new RuntimeException("Solde insuffisant");
        }

        sender.setBalance(sender.getBalance() - request.getAmount());
        receiver.setBalance(receiver.getBalance() + request.getAmount());

        walletRepository.save(sender);
        walletRepository.save(receiver);

        Transaction transactionSender = new Transaction();
        transactionSender.setType("TRANSFERT");
        transactionSender.setMontant(request.getAmount());
        transactionSender.setFrais(0.0);
        transactionSender.setDescription("Transfert vers " + request.getReceiverPhone());
        transactionSender.setDate(LocalDateTime.now());
        transactionSender.setWallet(sender);
        transactionRepository.save(transactionSender);

        Transaction transactionReceiver = new Transaction();
        transactionReceiver.setType("TRANSFERT");
        transactionReceiver.setMontant(request.getAmount());
        transactionReceiver.setFrais(0.0);
        transactionReceiver.setDescription("Transfert reçu de " + request.getSenderPhone());
        transactionReceiver.setDate(LocalDateTime.now());
        transactionReceiver.setWallet(receiver);
        transactionRepository.save(transactionReceiver);

        return sender;
    }

    // 1.9 Payer une facture du mois en cours
    public Object payFacture(PaiementRequest request) {
        Wallet wallet = getWalletByPhone(request.getPhoneNumber());

        if (wallet.getBalance() < request.getAmount()) {
            throw new RuntimeException("Solde insuffisant");
        }

        // Appel au payment-service
        String url = paymentServiceUrl + "/api/factures/" + wallet.getCode()
                + "/payer-mois?serviceName=" + request.getServiceName();
        ResponseEntity<Object> response = restTemplate.postForEntity(url, null, Object.class);

        wallet.setBalance(wallet.getBalance() - request.getAmount());
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setType("PAIEMENT");
        transaction.setMontant(request.getAmount());
        transaction.setFrais(0.0);
        transaction.setDescription("Paiement facture " + request.getServiceName());
        transaction.setDate(LocalDateTime.now());
        transaction.setWallet(wallet);
        transactionRepository.save(transaction);

        return response.getBody();
    }

    // 1.10 Payer des factures spécifiques
    public Object payFactures(PaiementRequest request) {
        Wallet wallet = getWalletByPhone(request.getPhoneNumber());

        // Appel au payment-service
        String url = paymentServiceUrl + "/api/factures/payer";
        ResponseEntity<Object> response = restTemplate.postForEntity(url, request.getFactureReferences(), Object.class);

        Transaction transaction = new Transaction();
        transaction.setType("PAIEMENT");
        transaction.setMontant(request.getAmount() != null ? request.getAmount() : 0.0);
        transaction.setFrais(0.0);
        transaction.setDescription("Paiement factures spécifiques " + request.getServiceName());
        transaction.setDate(LocalDateTime.now());
        transaction.setWallet(wallet);
        transactionRepository.save(transaction);

        return response.getBody();
    }

    // 1.11 Historique des transactions
    public List<Transaction> getTransactions(String phoneNumber) {
        Wallet wallet = getWalletByPhone(phoneNumber);
        return transactionRepository.findByWalletOrderByDateDesc(wallet);
    }
}