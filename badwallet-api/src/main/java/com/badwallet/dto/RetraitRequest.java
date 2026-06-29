package com.badwallet.dto;

import lombok.Data;

@Data
public class RetraitRequest {
    private String phoneNumber;
    private Double amount;
}