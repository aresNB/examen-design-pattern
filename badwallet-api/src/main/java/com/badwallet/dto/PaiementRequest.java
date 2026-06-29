package com.badwallet.dto;

import lombok.Data;
import java.util.List;

@Data
public class PaiementRequest {
    private String phoneNumber;
    private String serviceName;
    private Double amount;
    private List<String> factureReferences;
}