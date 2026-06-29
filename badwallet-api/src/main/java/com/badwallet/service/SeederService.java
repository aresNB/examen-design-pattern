package com.badwallet.service;

import com.badwallet.model.Transaction;
import com.badwallet.model.Wallet;
import com.badwallet.repository.TransactionRepository;
import com.badwallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class SeederService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public String seed(int numWallets, int eventsPerWallet) {
        List<String> types = List.of("DEPOT", "RETRAIT", "TRANSFERT", "PAIEMENT");
        Random random = new Random();
        int totalTransactions = 0;

        for (int i = 1; i <= numWallets; i++) {
            String phone = "+22177000" + String.format("%04d", i);
            String email = "seed" + i + "@gmail.com";
            String code = String.format("WLT-SEED-%04d", i);

            if (walletRepository.findByPhoneNumber(phone).isPresent())
                continue;

            Wallet wallet = new Wallet();
            wallet.setPhoneNumber(phone);
            wallet.setEmail(email);
            wallet.setCode(code);
            wallet.setCurrency("XOF");
            wallet.setBalance(50000.0 + random.nextInt(950000));
            walletRepository.save(wallet);

            for (int j = 0; j < eventsPerWallet; j++) {
                Transaction t = new Transaction();
                t.setType(types.get(random.nextInt(types.size())));
                t.setMontant(1000.0 + random.nextInt(49000));
                t.setFrais(0.0);
                t.setDescription("Transaction seed #" + j);
                t.setDate(LocalDateTime.now().minusDays(random.nextInt(30)));
                t.setWallet(wallet);
                transactionRepository.save(t);
                totalTransactions++;
            }
        }

        return "Seeder terminé : " + numWallets + " wallets, " + totalTransactions + " transactions générées !";
    }
}