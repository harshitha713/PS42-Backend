package com.klu.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.payment.entity.Payment;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {
}