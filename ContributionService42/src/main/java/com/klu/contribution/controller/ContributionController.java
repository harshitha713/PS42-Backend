
package com.klu.contribution.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import com.klu.contribution.entity.Contribution;
import com.klu.contribution.repository.ContributionRepository;

@RestController
@RequestMapping("/contributions")
public class ContributionController {

    private final ContributionRepository repository;
    private final RestClient restClient;

    public ContributionController(
            ContributionRepository repository,
            RestClient restClient) {
        this.repository = repository;
        this.restClient = restClient;
    }

    @PostMapping
    public ResponseEntity<Contribution> create(
            @RequestBody Contribution contribution) {

        if (contribution.getAmount() == null
                || contribution.getAmount() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        contribution.setStatus("PENDING");
        Contribution saved = repository.save(contribution);

        PaymentResponse payment;

        try {
            payment = restClient.post()
                    .uri("http://localhost:8089/payments")
                    .body(new PaymentRequest(
                            saved.getId(),
                            saved.getAmount()))
                    .retrieve()
                    .body(PaymentResponse.class);

            System.out.println("Payment response: " + payment);

        } catch (Exception e) {
            System.out.println(
                    "PAYMENT SERVICE ERROR: " + e.getMessage());

            saved.setStatus("FAILED");
            return ResponseEntity.ok(repository.save(saved));
        }

        if (payment == null
                || !"SUCCESS".equalsIgnoreCase(
                        payment.paymentStatus())) {

            saved.setStatus("FAILED");
            return ResponseEntity.ok(repository.save(saved));
        }

        saved.setStatus("SUCCESS");
        saved = repository.save(saved);

        try {
            restClient.patch()
                    .uri("http://localhost:8086/campaigns/"
                            + saved.getCampaignId()
                            + "/contribute?amount="
                            + saved.getAmount())
                    .retrieve()
                    .toBodilessEntity();

            System.out.println("Campaign updated successfully.");

        } catch (Exception e) {
            System.out.println(
                    "CAMPAIGN SERVICE ERROR: " + e.getMessage());

            return ResponseEntity.internalServerError().body(saved);
        }

        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public List<Contribution> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contribution> getById(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    public record PaymentRequest(
            Long contributionId,
            Double amount) {
    }

    public record PaymentResponse(
            String paymentStatus) {
    }
}
