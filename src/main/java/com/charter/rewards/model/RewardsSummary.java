package com.charter.rewards.model;

import java.time.Month;
import java.util.Map;

public class RewardsSummary {
	private String customerId;
	private Map<Month, Integer> monthlyPoints;
	private int totalPoints;

	public RewardsSummary() {
		super();
	}

	public RewardsSummary(String customerId, Map<Month, Integer> monthlyPoints, int totalPoints) {
		super();
		this.customerId = customerId;
		this.monthlyPoints = monthlyPoints;
		this.totalPoints = totalPoints;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public Map<Month, Integer> getMonthlyPoints() {
		return monthlyPoints;
	}

	public void setMonthlyPoints(Map<Month, Integer> monthlyPoints) {
		this.monthlyPoints = monthlyPoints;
	}

	public int getTotalPoints() {
		return totalPoints;
	}

	public void setTotalPoints(int totalPoints) {
		this.totalPoints = totalPoints;
	}

}
