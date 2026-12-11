package com.genius.budgetmanager.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.repository.CampaignRepository;

@Component
public class CampaignHelper {

    @Autowired
    private CampaignRepository campaignRepository;

    public List<Campaign> getAllCampaigns() {
        return campaignRepository.findAll();
    }

    public Campaign getCampaignById(Long id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + id));
    }

    public List<Campaign> getCampaignsByStatus(String status) {
        return campaignRepository.findAll().stream()
                .filter(campaign -> campaign.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public List<Campaign> getCampaignsByClient(String client) {
        return campaignRepository.findAll().stream()
                .filter(campaign -> campaign.getClient().equalsIgnoreCase(client))
                .collect(Collectors.toList());
    }

}
