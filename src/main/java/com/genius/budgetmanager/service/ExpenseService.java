package com.genius.budgetmanager.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.genius.budgetmanager.model.Campaign;
import com.genius.budgetmanager.model.Expense;
import com.genius.budgetmanager.repository.CampaignRepository;

@Service
public class ExpenseService {

    @Autowired
    private CampaignRepository repository;

    @Autowired
    private CampaignHelper campaignHelper;

    public List<Expense> getExpensesByCampaign(Long campaignId) {
        campaignHelper.getCampaignById(campaignId);

        return repository.findExpensesByCampaignId(campaignId);
    }

    public Expense addExpense(Long campaignId, Expense expense) {
        Campaign campaign = campaignHelper.getCampaignById(campaignId);

        expense.setCampaignId(campaignId);
        campaign.setSpent(campaign.getSpent() + expense.getAmount());
        return repository.saveExpense(expense);
    }
}
