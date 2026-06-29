package com.badwallet.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/external")
@RequiredArgsConstructor
public class ExternalFactureController {

    private final RestTemplate restTemplate;

    @Value("${payment.service.url}")
    private String paymentServiceUrl;

    // 2.2 Consulter les factures impayées du mois en cours
    @GetMapping("/factures/{walletCode}/current")
    public ResponseEntity<Object> getFacturesDuMois(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {

        String url = paymentServiceUrl + "/api/factures/" + walletCode + "/current";
        if (unite != null && !unite.isEmpty()) {
            url += "?unite=" + unite;
        }

        Object response = restTemplate.getForObject(url, Object.class);
        return ResponseEntity.ok(response);
    }

    // 2.4 Consulter les factures impayées sur une période
    @GetMapping("/factures/{walletCode}/periode")
    public ResponseEntity<Object> getFacturesSurPeriode(
            @PathVariable String walletCode,
            @RequestParam String debut,
            @RequestParam String fin) {

        String url = paymentServiceUrl + "/api/factures/" + walletCode
                + "/periode?debut=" + debut + "&fin=" + fin;

        Object response = restTemplate.getForObject(url, Object.class);
        return ResponseEntity.ok(response);
    }
}