package com.badwallet.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type; // DEPOT, RETRAIT, TRANSFERT, PAIEMENT
    private Double montant;
    private Double frais; // frais de retrait
    private String description;
    private LocalDateTime date;

    @ManyToOne
    @JoinColumn(name = "wallet_id")
    private Wallet wallet;
}