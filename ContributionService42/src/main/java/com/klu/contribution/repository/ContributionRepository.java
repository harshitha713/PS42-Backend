package com.klu.contribution.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.contribution.entity.Contribution;

public interface ContributionRepository
        extends JpaRepository<Contribution, Long> {
}