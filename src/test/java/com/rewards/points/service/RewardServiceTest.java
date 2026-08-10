package com.rewards.points.service;

import com.rewards.points.Repository.TransactionRepository;
import com.rewards.points.exception.RewardProcessException;
import com.rewards.points.model.Customer;
import com.rewards.points.model.CustomerRewardResponse;
import com.rewards.points.model.Transaction;
import com.rewards.points.model.TransactionRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RewardServiceTest {

    @InjectMocks
    private RewardService rewardService;

    @Mock
    private TransactionRepository transactionRepository;

    public void setup()
    {

        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setName("Tony");
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setName("Chris");
        Transaction transaction1 = new Transaction();
        transaction1.setAmount(120.0);
        transaction1.setTransactionDate(LocalDate.of(2026, 5, 12));
        transaction1.setCustomer(customer1);
        Transaction transaction2 = new Transaction();
        transaction2.setAmount(75.0);
        transaction2.setTransactionDate(LocalDate.of(2026, 6, 21));
        transaction2.setCustomer(customer1);
        Transaction transaction3 = new Transaction();
        transaction3.setAmount(110.0);
        transaction3.setTransactionDate(LocalDate.of(2026, 5, 12));
        transaction3.setCustomer(customer2);
        when(transactionRepository.findByTransactionId(any())).thenReturn(transaction1,transaction2,transaction3);

    }

    private static List<TransactionRequest> getTransactionRequests()
    {
        TransactionRequest transactionRequest = new TransactionRequest();
        transactionRequest.setTransactionId("transaction-11190");
        TransactionRequest transactionRequest1 = new TransactionRequest();
        transactionRequest1.setTransactionId("transaction-12323");
        TransactionRequest transactionRequest2 = new TransactionRequest();
        transactionRequest2.setTransactionId("transaction-29976");
        List< TransactionRequest> transactionRequestList = Arrays.asList(transactionRequest,transactionRequest1,transactionRequest2);
        return  transactionRequestList;
    }

    @Test
    public void test_getAllCustomerRewards_MultiTransactions_success()
    {
        setup();
        CustomerRewardResponse customerRewardsResponse = rewardService.getAllCustomerRewards(getTransactionRequests());
        assertNotNull(customerRewardsResponse);
        assertEquals(115,customerRewardsResponse.getCustomerRewards().get(0).getTotalPoints());
        assertEquals(70,customerRewardsResponse.getCustomerRewards().get(1).getTotalPoints());
        assertEquals("Tony",customerRewardsResponse.getCustomerRewards().get(0).getCustomerName());
        assertEquals(90,customerRewardsResponse.getCustomerRewards().get(0).getMonthlyPoints().get("MAY"));
        assertEquals(25,customerRewardsResponse.getCustomerRewards().get(0).getMonthlyPoints().get("JUNE"));
        assertEquals(70,customerRewardsResponse.getCustomerRewards().get(1).getMonthlyPoints().get("MAY"));
        assertEquals("Chris",customerRewardsResponse.getCustomerRewards().get(1).getCustomerName());
    }

    @Test
    public void test_getAllCustomerRewards_failure()
    {
        when(transactionRepository.findByTransactionId(anyString())).thenReturn(null);
        CustomerRewardResponse allCustomerRewards = rewardService.getAllCustomerRewards(List.copyOf(getTransactionRequests()));
        assertTrue(allCustomerRewards.getCustomerRewards().isEmpty());
    }

    @Test
    public void test_EmptyTransaction_getAllCustomerRewards()
    {
        when(transactionRepository.findByTransactionId(anyString())).thenReturn(new Transaction());
        RewardProcessException rewardProcessException = assertThrows(RewardProcessException.class, () -> rewardService.getAllCustomerRewards(getTransactionRequests()));
        assertEquals(" Exception occurred while processing ",rewardProcessException.getMessage());
    }

    @Test
    public void test_NegativeAmount()
    {
        Customer customer = new Customer();
        customer.setId(2L);
        customer.setName("Chris");
        Transaction transaction = new Transaction();
        transaction.setAmount(-120.0);
        transaction.setTransactionDate(LocalDate.of(2026, 5, 15));
        transaction.setCustomer(customer);
        when(transactionRepository.findByTransactionId(any())).thenReturn(transaction);
        CustomerRewardResponse customerRewardsResponse = rewardService.getAllCustomerRewards(List.copyOf(getTransactionRequests()));
        assertEquals(2L,customerRewardsResponse.getCustomerRewards().get(0).getCustomerId());
        assertEquals(0,customerRewardsResponse.getCustomerRewards().get(0).getTotalPoints());
        assertEquals(0,customerRewardsResponse.getCustomerRewards().get(0).getMonthlyPoints().get("MAY"));
    }

    @Test
    public void test_NotApplicable_Amount()
    {
        Customer customer = new Customer();
        customer.setId(2L);
        customer.setName("Chris");
        Transaction transaction = new Transaction();
        transaction.setAmount(20.0);
        transaction.setTransactionDate(LocalDate.of(2026, 5, 18));
        transaction.setCustomer(customer);
        when(transactionRepository.findByTransactionId(anyString())).thenReturn(transaction);
        CustomerRewardResponse customerRewardsResponse = rewardService.getAllCustomerRewards(getTransactionRequests());
        assertEquals(2L,customerRewardsResponse.getCustomerRewards().get(0).getCustomerId());
        assertEquals(0,customerRewardsResponse.getCustomerRewards().get(0).getTotalPoints());
        assertEquals(0,customerRewardsResponse.getCustomerRewards().get(0).getMonthlyPoints().get("MAY"));
    }
}
