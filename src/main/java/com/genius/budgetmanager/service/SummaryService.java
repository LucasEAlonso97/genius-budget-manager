package com.genius.budgetmanager.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.genius.budgetmanager.model.BudgetSummary;
import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.model.ClientSummary;
import com.genius.budgetmanager.model.GlobalBudgetSummary;
import com.genius.budgetmanager.repository.CampaignRepository;

@Service
public class SummaryService {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private CampaignHelper campaignHelper;

    public GlobalBudgetSummary getGlobalBudgetSummary() {
        List<Campaign> active = campaignRepository.findAll().stream()
                .filter(campaign -> "active".equalsIgnoreCase(campaign.getStatus()))
                .collect(Collectors.toList());

        double totalBudget    = active.stream().mapToDouble(Campaign::getBudget).sum();
        double totalSpent     = active.stream().mapToDouble(Campaign::getSpent).sum();
        double totalAvailable = totalBudget - totalSpent;
        double pct = totalBudget > 0
                ? Math.round((totalSpent / totalBudget) * 10000.0) / 100.0
                : 0.0;

        GlobalBudgetSummary summary = new GlobalBudgetSummary();
        summary.setActiveCampaigns(active.size());
        summary.setTotalBudget(totalBudget);
        summary.setTotalSpent(totalSpent);
        summary.setTotalAvailable(totalAvailable);
        summary.setConsumptionPercentage(pct);
        return summary;
    }

    public BudgetSummary getBudgetSummary(Long campaignId) {
        Campaign campaign = campaignHelper.getCampaignById(campaignId);

        BudgetSummary summary = new BudgetSummary();
        summary.setCampaignId(campaign.getId());
        summary.setCampaignName(campaign.getName());
        summary.setClient(campaign.getClient());
        summary.setTotalBudget(campaign.getBudget());
        summary.setSpent(campaign.getSpent());
        summary.setRemaining(campaign.getBudget() - campaign.getSpent());
        summary.setPercentageUsed(
                Math.round((campaign.getSpent() / campaign.getBudget()) * 10000.0) / 100.0
        );

        return summary;
    }

    public ClientSummary getSummaryByClientAndStatus(String client, String status) {
        List<Campaign> campaigns = campaignRepository.findAll().stream()
                .filter(campaign -> campaign.getClient().equals(client) && campaign.getStatus().equals(status))
                .collect(Collectors.toList());

        if (campaigns.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No campaigns found for client: " + client + " and status: " + status);
        }

        double totalBudget    = campaigns.stream().mapToDouble(Campaign::getBudget).sum();
        double totalSpent     = campaigns.stream().mapToDouble(Campaign::getSpent).sum();
        double totalAvailable = totalBudget - totalSpent;

        ClientSummary clientSummary = new ClientSummary();
        clientSummary.setClient(client);
        clientSummary.setTotalBudget(totalBudget);
        clientSummary.setTotalSpent(totalSpent);
        clientSummary.setTotalAvailable(totalAvailable);
        clientSummary.setActiveCampaigns(campaigns.size());

        return clientSummary;
    }

}
