package com.charter.rewards.service.impl;

import java.time.Month;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.charter.rewards.entity.dto.TransactionResponse;
import com.charter.rewards.model.RewardsSummary;
import com.charter.rewards.service.PurchaseTransactionsService;
import com.charter.rewards.service.RewardsService;

@Service
public class RewardsServiceImpl implements RewardsService {

	private final PurchaseTransactionsService purchaseTransactionsService;

	public RewardsServiceImpl(PurchaseTransactionsService purchaseTransactionsService) {
		this.purchaseTransactionsService = purchaseTransactionsService;
	}

	@Override
	public List<RewardsSummary> getAllRewards() {
		List<TransactionResponse> transactions = purchaseTransactionsService.fetchAllTransactions();

		Map<String, List<TransactionResponse>> byCustomer = transactions.stream()
				.filter(x -> x.getCustomerId() != null && !x.getCustomerId().isBlank())
				.collect(Collectors.groupingBy(TransactionResponse::getCustomerId));

		List<RewardsSummary> rewardsSummaries = new ArrayList<>();

		for (Map.Entry<String, List<TransactionResponse>> entry : byCustomer.entrySet()) {
			String customerId = entry.getKey();
			List<TransactionResponse> customerTransactions = entry.getValue();

			rewardsSummaries.add(calculateRewards(customerId, customerTransactions));
		}
		rewardsSummaries.sort(Comparator.comparing(RewardsSummary::getCustomerId));
		return rewardsSummaries;
	}

	@Override
	public RewardsSummary getRewardsByCustomerId(String customerId) {
		List<TransactionResponse> transactions = purchaseTransactionsService.getTransactionByCustomerId(customerId);
		return calculateRewards(customerId, transactions);
	}

	private RewardsSummary calculateRewards(String customerId, List<TransactionResponse> transactions) {

		Map<Month, Integer> monthlyPoints = new EnumMap<>(Month.class);

		int totalPoints = 0;

		for (TransactionResponse t : transactions) {
			if (t.getDate() == null) {
				continue;
			}

			int points = (int) Math.round(PurchaseTransactionsImpl.calculatePointsForTransaction(t.getAmount()));
			totalPoints += points;

			Month month = t.getDate().getMonth();
			Integer current = monthlyPoints.get(month);
			monthlyPoints.put(month, (current == null ? 0 : current) + points);
		}

		return new RewardsSummary(customerId, monthlyPoints, totalPoints);
	}

}
