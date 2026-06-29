package com.badwallet.dto;

import lombok.Data;

@Data
public class TransfertRequest {
    private String senderPhone;
    private String receiverPhone;
    private Double amount;
}