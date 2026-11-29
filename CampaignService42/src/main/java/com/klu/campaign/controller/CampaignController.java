
package com.klu.campaign.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.campaign.entity.Campaign;
import com.klu.campaign.repository.CampaignRepository;

@RestController
@RequestMapping("/campaigns")
public class CampaignController {

    private final CampaignRepository repository;

    public CampaignController(CampaignRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Campaign> create(
            @RequestBody Campaign campaign) {

        if (campaign.getCollectedAmount() == null) {
            campaign.setCollectedAmount(0.0);
        }

        if (campaign.getStatus() == null) {
            campaign.setStatus("ACTIVE");
        }

        return ResponseEntity.ok(repository.save(campaign));
    }

    @GetMapping
    public List<Campaign> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Campaign> getById(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update campaign funding after successful payment
    @PatchMapping("/{id}/contribute")
    public ResponseEntity<Campaign> contribute(
            @PathVariable Long id,
            @RequestParam Double amount) {

        if (amount == null || amount <= 0) {
            return ResponseEntity.badRequest().build();
        }

        return repository.findById(id)
                .map(campaign -> {

                    double collected =
                            campaign.getCollectedAmount() == null
                            ? 0.0 : campaign.getCollectedAmount();

                    campaign.setCollectedAmount(collected + amount);

                    if (campaign.getGoalAmount() != null
                            && campaign.getGoalAmount() > 0
                            && campaign.getCollectedAmount()
                                    >= campaign.getGoalAmount()) {
                        campaign.setStatus("COMPLETED");
                    }

                    return ResponseEntity.ok(
                            repository.save(campaign));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Smart Campaign Funding Progress
    @GetMapping("/{id}/progress")
    public ResponseEntity<FundingProgress> getProgress(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(campaign -> {

                    double goal = campaign.getGoalAmount() == null
                            ? 0.0 : campaign.getGoalAmount();

                    double collected =
                            campaign.getCollectedAmount() == null
                            ? 0.0 : campaign.getCollectedAmount();

                    double percentage = goal > 0
                            ? Math.min((collected / goal) * 100, 100)
                            : 0.0;

                    double remaining = Math.max(goal - collected, 0);

                    if (goal > 0 && collected >= goal) {
                        campaign.setStatus("COMPLETED");
                    }

                    repository.save(campaign);

                    FundingProgress progress = new FundingProgress(
                            campaign.getId(),
                            campaign.getTitle(),
                            goal,
                            collected,
                            percentage,
                            remaining,
                            campaign.getStatus()
                    );

                    return ResponseEntity.ok(progress);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Campaign> update(
            @PathVariable Long id,
            @RequestBody Campaign campaign) {

        return repository.findById(id)
                .map(existing -> {
                    existing.setTitle(campaign.getTitle());
                    existing.setGoalAmount(campaign.getGoalAmount());
                    existing.setCollectedAmount(
                            campaign.getCollectedAmount());
                    existing.setStatus(campaign.getStatus());

                    return ResponseEntity.ok(
                            repository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.ok(
                "Campaign deleted successfully");
    }

    public record FundingProgress(
            Long campaignId,
            String title,
            Double goalAmount,
            Double collectedAmount,
            Double progressPercentage,
            Double remainingAmount,
            String status) {
    }
}
