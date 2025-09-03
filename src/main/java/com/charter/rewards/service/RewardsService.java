package com.charter.rewards.service;

import java.util.List;

import com.charter.rewards.model.RewardsSummary;

public interface RewardsService {

	List<RewardsSummary> getAllRewards();

	RewardsSummary getRewardsByCustomerId(String customerId);

}
