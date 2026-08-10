package com.rewards.points.controller;

import com.rewards.points.model.CustomerRewardResponse;
import com.rewards.points.model.CustomerRewards;
import com.rewards.points.model.TransactionRequest;
import com.rewards.points.service.RewardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class RewardControllerTest {

    @InjectMocks
    private RewardController rewardController;

    @Mock
    private RewardService rewardService;

    public List<TransactionRequest> getTransactions()
    {
        TransactionRequest transactionRequest = new TransactionRequest();
        transactionRequest.setTransactionId("transaction-11190");
        TransactionRequest transactionRequest1 = new TransactionRequest();
        transactionRequest1.setTransactionId("transaction-12323");
        return List.of(transactionRequest,transactionRequest1);
    }
    @Test
    public void test_getAllRewards_200()
    {
        CustomerRewards customerRewards = new CustomerRewards();
        customerRewards.setCustomerId(900L);
        customerRewards.setCustomerName("mark");
        Map<String, Integer> monthlyPoints = new HashMap<>();
        monthlyPoints.put("MAY",250);
        customerRewards.setMonthlyPoints(monthlyPoints);
        customerRewards.setTotalPoints(250);
        CustomerRewardResponse customerRewardResponse = new CustomerRewardResponse();
        customerRewardResponse.setCustomerRewards(List.of(customerRewards));
        customerRewardResponse.setMissingTransactions(new ArrayList<>());
        Mockito.when(rewardService.getAllCustomerRewards(any())).thenReturn(customerRewardResponse);
        ResponseEntity<CustomerRewardResponse> rewardsResponse = rewardController.calculatePoints(getTransactions());
        assertEquals(200,rewardsResponse.getStatusCode().value());
    }

    @Test
    public void test_getAllRewards_206()
    {
        CustomerRewardResponse customerRewardResponse = new CustomerRewardResponse();
        customerRewardResponse.setCustomerRewards(new ArrayList<>());
        customerRewardResponse.setMissingTransactions(List.of("transaction-2345"));
        Mockito.when(rewardService.getAllCustomerRewards(any())).thenReturn(customerRewardResponse);
        ResponseEntity<CustomerRewardResponse> rewardsResponse = rewardController.calculatePoints(List.copyOf(getTransactions()));
        assertEquals(206,rewardsResponse.getStatusCode().value());
    }

}
