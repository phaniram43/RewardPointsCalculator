package com.rewards.points.service;

import com.rewards.points.repository.TransactionRepository;
import com.rewards.points.exception.RewardProcessException;
import com.rewards.points.model.CustomerRewardResponse;
import com.rewards.points.model.CustomerRewards;
import com.rewards.points.model.Transaction;
import com.rewards.points.model.TransactionRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RewardService {

    private TransactionRepository transactionRepository;

    public RewardService(TransactionRepository transactionRepository)
    {
        this.transactionRepository = transactionRepository;
    }
    /**
     * Fetches and calculates reward points for all customers based on their transactions.
     *
     * <p>
     * This method retrieves all transactions from the database along with associated customer details,
     * groups them by customer, and calculates reward points based on the following business rules:
     * </p>
     *
     * <ul>
     *     <li>2 points for every dollar spent over $100</li>
     *     <li>1 point for every dollar spent between $50 and $100</li>
     *     <li>No points for transactions below $50</li>
     * </ul>
     *
     * <p>
     * For each customer:
     * <ul>
     *     <li>Transactions are grouped by month</li>
     *     <li>Monthly reward points are calculated</li>
     *     <li>Total reward points across all months are aggregated</li>
     * </ul>
     * </p>
     *
     * <p>
     * The result is returned as a list of {@link CustomerRewardResponse} objects,
     * each containing:
     * <ul>
     *     <li>Customer ID</li>
     *     <li>Customer Name</li>
     *     <li>Monthly reward points</li>
     *     <li>Total reward points</li>
     * </ul>
     * </p>
     *
     * @return List of {@link CustomerRewardResponse} containing reward details for all customers
     *
     * @throws RewardProcessException if no transactions are found or processing fails
     *
     * @see #calculatePoints(double)
     */
    public CustomerRewardResponse getAllCustomerRewards(List<TransactionRequest> transactionRequestList) {
        try {
            List<Transaction> transactionList = new ArrayList<>();
            List<String> missingTransactionList = new ArrayList<>();
            transactionRequestList.forEach(
                    transactionRequest -> {
                        Transaction transaction = transactionRepository.findByTransactionId(transactionRequest.getTransactionId());
                        if(transaction!=null) {
                            transactionList.add(transaction);
                        }
                        else {
                            missingTransactionList.add(transactionRequest.getTransactionId());
                        }
                    }
            );
            Map<Long, List<Transaction>> customerMap = transactionList.stream()
                    .collect(Collectors.groupingBy(transaction -> transaction.getCustomer().getId()));
            List<CustomerRewards> customerRewardsList = new ArrayList<>();

            for (Map.Entry<Long, List<Transaction>> entry : customerMap.entrySet()) {
                Long customerId = entry.getKey();
                List<Transaction> customerTransactions = entry.getValue();
                Map<String, Integer> monthlyPoints = new HashMap<>();
                int totalPoints = 0;
                for (Transaction t : customerTransactions) {
                    int points = calculatePoints(t.getAmount());
                    if(!t.getTransactionDate().isBefore(LocalDate.now().minusMonths(3))) {
                        String month = t.getTransactionDate().getMonth().toString();
                        monthlyPoints.put(
                                month,
                                monthlyPoints.getOrDefault(month, 0) + points);
                        totalPoints = totalPoints + points;
                    }
                }
                CustomerRewards customerRewards = new CustomerRewards();
                customerRewards.setCustomerId(customerId);
                customerRewards.setCustomerName(customerTransactions.get(0).getCustomer().getName());
                customerRewards.setMonthlyPoints(monthlyPoints);
                customerRewards.setTotalPoints(totalPoints);
                customerRewardsList.add(customerRewards);
            }
            CustomerRewardResponse customerRewardResponse = new CustomerRewardResponse();
            customerRewardResponse.setCustomerRewards(customerRewardsList);
            customerRewardResponse.setMissingTransactions(missingTransactionList);
            return customerRewardResponse;
        }
        catch (Exception e)
        {
            throw new RewardProcessException(" Exception occurred while processing ");
        }
    }

    /**
 * Fetches and calculates reward points for all customers based on their transaction amount.
 *
 * <p>
 * This method calculates reward points based on the amount provided
 * </p>
 */

 public static int calculatePoints(double amount) {
        int points = 0;
        if (amount > 100) {
            points = (int) (points + (amount - 100) * 2);
            points = points + 50;
        } else if (amount > 50) {
            points = (int) (points +  (amount - 50));
        }
        return points;
    }
}