package com.rewards.points.model;

import java.util.List;

public class CustomerRewardResponse {

    private List<CustomerRewards> customerRewards;
    private List<String> missingTransactions;

    public List<CustomerRewards> getCustomerRewards() {
        return customerRewards;
    }

    public void setCustomerRewards(List<CustomerRewards> customerRewards) {
        this.customerRewards = customerRewards;
    }

    public List<String> getMissingTransactions() {
        return missingTransactions;
    }

    public void setMissingTransactions(List<String> missingTransactions) {
        this.missingTransactions = missingTransactions;
    }
}
