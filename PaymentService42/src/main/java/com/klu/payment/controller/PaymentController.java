
package com.klu.payment.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.payment.entity.Payment;
import com.klu.payment.repository.PaymentRepository;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentRepository repository;

    public PaymentController(PaymentRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Payment> create(
            @RequestBody Payment payment) {

        if (payment.getContributionId() == null
                || payment.getAmount() == null
                || payment.getAmount() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        // Simulated payment processing
        if (payment.getAmount() <= 100000) {
            payment.setPaymentStatus("SUCCESS");
        } else {
            payment.setPaymentStatus("FAILED");
        }

        return ResponseEntity.ok(repository.save(payment));
    }

    @GetMapping
    public List<Payment> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getById(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
