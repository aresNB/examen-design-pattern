package com.badwallet;

import com.badwallet.model.Wallet;
import com.badwallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final WalletRepository walletRepository;

    @Override
    public void run(String... args) throws Exception {
        List<Wallet> wallets = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {
            Wallet wallet = new Wallet();
            wallet.setPhoneNumber("+22177000000" + i);
            wallet.setEmail("client" + i + "@gmail.com");
            wallet.setCode(String.format("WLT-%07d", i));
            wallet.setCurrency("XOF");
            wallet.setBalance(100000.0 * i);
            wallets.add(wallet);
        }

        walletRepository.saveAll(wallets);
        System.out.println("✅ DataSeeder : " + wallets.size() + " portefeuilles générés !");
    }
}