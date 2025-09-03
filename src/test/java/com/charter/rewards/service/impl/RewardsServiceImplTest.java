package com.charter.rewards.service.impl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.charter.rewards.entity.dto.TransactionResponse;
import com.charter.rewards.model.RewardsSummary;
import com.charter.rewards.service.PurchaseTransactionsService;

class RewardsServiceImplTest {

	@Mock
	private PurchaseTransactionsService mockPurchaseTransactionsService;

	@InjectMocks
	private RewardsServiceImpl rewardsServiceImpl;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	private TransactionResponse tx(long id, String cust, String date, double amount, double rewards) {
		TransactionResponse r = new TransactionResponse();
		r.setId(id);
		r.setCustomerId(cust);
		r.setDate(LocalDate.parse(date));
		r.setAmount(amount);
		r.setRewards(rewards);
		return r;
	}

	@Test
	@DisplayName("getRewardsByCustomerId aggregates monthly and total points")
	void perCustomer_ok() {
		List<TransactionResponse> customerTx = List.of(tx(1, "cust101", "2025-07-10", 120.0, 90.0),
				tx(2, "cust101", "2025-08-02", 90.0, 40.0));
		when(mockPurchaseTransactionsService.getTransactionByCustomerId(anyString())).thenReturn(customerTx);

		RewardsSummary s = rewardsServiceImpl.getRewardsByCustomerId("cust101");

		assertThat(s.getCustomerId(), is("cust101"));
		assertThat(s.getTotalPoints(), is(130));
		Map<Month, Integer> byMonth = s.getMonthlyPoints();
		assertThat(byMonth.get(Month.JULY), is(90));
		assertThat(byMonth.get(Month.AUGUST), is(40));
	}

	@Test
	@DisplayName("getAllRewards groups by customer and returns summaries")
	void allCustomers_ok() {
		List<TransactionResponse> all = List.of(tx(1, "A", "2025-07-01", 120.0, 90.0),
				tx(2, "A", "2025-07-15", 90.0, 40.0), tx(3, "B", "2025-08-01", 130.0, 110.0));
		when(mockPurchaseTransactionsService.fetchAllTransactions()).thenReturn(all);

		List<RewardsSummary> summaries = rewardsServiceImpl.getAllRewards();

		assertThat(summaries, hasSize(2));
		RewardsSummary sa = summaries.stream().filter(x -> "A".equals(x.getCustomerId())).findFirst().orElseThrow();
		RewardsSummary sb = summaries.stream().filter(x -> "B".equals(x.getCustomerId())).findFirst().orElseThrow();

		assertThat(sa.getTotalPoints(), is(130)); // 90 + 40
		assertThat(sa.getMonthlyPoints().get(Month.JULY), is(130));
		assertThat(sb.getTotalPoints(), is(110));
		assertThat(sb.getMonthlyPoints().get(Month.AUGUST), is(110));
	}

	@Test
	void perCustomer_skipsNullDate() {
		List<TransactionResponse> txs = List.of(tx(1, "custN", "2025-07-10", 120.0, 90.0),
				tx(2, "custN", "2025-08-02", 90.0, 40.0), new TransactionResponse() {
					{
						setId(3L);
						setCustomerId("custN");
						setDate(null);
						setAmount(50.0);
						setRewards(0.0);
					}
				});
		when(mockPurchaseTransactionsService.getTransactionByCustomerId("custN")).thenReturn(txs);

		RewardsSummary s = rewardsServiceImpl.getRewardsByCustomerId("custN");
		assertThat(s.getTotalPoints(), is(130));
	}

	@Test
	void allRewards_empty() {
		when(mockPurchaseTransactionsService.fetchAllTransactions()).thenReturn(List.of());
		List<RewardsSummary> out = rewardsServiceImpl.getAllRewards();
		assertThat(out, hasSize(0));
	}

}
