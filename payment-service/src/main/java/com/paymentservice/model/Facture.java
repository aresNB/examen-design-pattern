package com.paymentservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "factures")
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reference; // ex: FAC-ISM-3-1
    private String walletCode; // ex: WLT-0000003
    private String serviceName; // ex: ISM, WOYAFAL
    private Double montant;
    private Boolean payee; // true = payée, false = impayée
    private LocalDate dateFacture; // date de la facture
    private LocalDate datePaiement; // date du paiement (null si pas encore payée)
}