package com.genius.budgetmanager.service;

import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.dto.CampaignRequest;
import com.genius.budgetmanager.dto.CampaignResponse;
import com.genius.budgetmanager.repository.CampaignRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class CampaignService {

    @Autowired
    private CampaignRepository repository;

    @Autowired
    private CampaignHelper campaignHelper;

    public CampaignResponse create(CampaignRequest request) {
        Double spentValue = (request.spent() != null) ? request.spent() : 0.0;

        String startDateStr = request.startDate().toString();
        String endDateStr = (request.endDate() != null) ? request.endDate().toString() : null;

        String statusValue = (request.status() != null && !request.status().isBlank())
            ? request.status().trim().toLowerCase()
            : "active";

        Campaign newCampaign = new Campaign(
            request.id(),
            request.name().trim(),
            request.client().trim(),
            request.type().trim(),
            statusValue,
            request.budget(),
            spentValue,
            request.currency().trim().toUpperCase(),
            startDateStr,
            endDateStr
        );

        Campaign saved = repository.save(newCampaign);
        return CampaignResponse.fromModel(saved);
    }

    public Campaign updateBudget(Long campaignId, Double newBudget) {
        Campaign campaign = campaignHelper.getCampaignById(campaignId);
        campaign.setSpent(0.0);
        campaign.setBudget(newBudget);
        return campaign;
    }
}
