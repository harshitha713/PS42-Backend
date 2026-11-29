package com.klu.campaign.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.campaign.entity.Campaign;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
}