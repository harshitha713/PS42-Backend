package com.klu.campaign;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

import com.klu.campaign.entity.Campaign;
import com.klu.campaign.repository.CampaignRepository;

@SpringBootTest
@Transactional
class CampaignIntegrationTest {

    @Autowired
    private CampaignRepository campaignRepository;

    @Test
    void testSaveAndRetrieveCampaign() {

        // 1. Create campaign
        Campaign campaign = new Campaign();
        campaign.setTitle("Startup Funding");
        campaign.setGoalAmount(10000.0);
        campaign.setCollectedAmount(0.0);
        campaign.setStatus("ACTIVE");

        // 2. Save campaign
        Campaign saved = campaignRepository.save(campaign);

        // 3. Check generated ID
        assertThat(saved.getId()).isNotNull();

        // 4. Retrieve campaign
        Campaign result = campaignRepository
                .findById(saved.getId())
                .orElseThrow();

        // 5. Verify details
        assertThat(result.getTitle()).isEqualTo("Startup Funding");
        assertThat(result.getGoalAmount()).isEqualTo(10000.0);
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
    }
}