package com.rewards.points.controller;

import com.rewards.points.model.TransactionRequest;
import com.rewards.points.service.RewardService;
import com.rewards.points.model.CustomerRewardResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    @Autowired
    private RewardService rewardService;

    /**
     * REST Controller for handling customer reward-related APIs.
     * Post Mapping {@link TransactionRequest} contains a list of transaction id's
     *
     * <p>
     * This controller exposes endpoints to retrieve reward points earned by customers
     * based on their transaction history. It delegates business logic to the
     * {@link RewardService} and returns {@link CustomerRewardResponse} the processed results as HTTP responses.
     * </p>
     *
     */
    @PostMapping("/calculateRewards")
    public ResponseEntity<CustomerRewardResponse> calculatePoints(@RequestBody List<TransactionRequest> transactionRequestList)
    {
        CustomerRewardResponse customerRewardResponse = rewardService.getAllCustomerRewards(transactionRequestList);
        if(!customerRewardResponse.getMissingTransactions().isEmpty())
        {
            return  new ResponseEntity<>(customerRewardResponse,HttpStatus.PARTIAL_CONTENT);
        }

        return new ResponseEntity<>(customerRewardResponse,HttpStatus.OK);
    }
}
