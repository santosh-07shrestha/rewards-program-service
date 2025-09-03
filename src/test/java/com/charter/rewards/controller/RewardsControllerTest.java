package com.charter.rewards.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Month;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.charter.rewards.model.RewardsSummary;
import com.charter.rewards.service.RewardsService;

@WebMvcTest(RewardsController.class)
class RewardsControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private RewardsService mockRewardsService;

	private RewardsSummary summary(String customerId, int total, Map<Month, Integer> monthly) {
		return new RewardsSummary(customerId, monthly, total);
	}

	@Test
	@DisplayName("GET /api/v1/rewards -> 200 and array of summaries")
	void getAllRewards_ok() throws Exception {
		Map<Month, Integer> m1 = new EnumMap<>(Month.class);
		m1.put(Month.JULY, 90);
		m1.put(Month.AUGUST, 40);
		Map<Month, Integer> m2 = new EnumMap<>(Month.class);
		m2.put(Month.JULY, 10);

		List<RewardsSummary> payload = List.of(summary("cust101", 130, m1), summary("cust202", 10, m2));
		when(mockRewardsService.getAllRewards()).thenReturn(payload);

		mockMvc.perform(get("/api/v1/rewards").accept(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].customerId", is("cust101")))
				.andExpect(jsonPath("$[0].totalPoints", is(130))).andExpect(jsonPath("$[1].customerId", is("cust202")));
	}

	@Test
	@DisplayName("GET /api/v1/rewards/{customerId} -> 200 and single summary")
	void getRewardsByCustomer_ok() throws Exception {
		Map<Month, Integer> monthly = new EnumMap<>(Month.class);
		monthly.put(Month.SEPTEMBER, 75);

		RewardsSummary one = summary("custX", 75, monthly);
		when(mockRewardsService.getRewardsByCustomerId(anyString())).thenReturn(one);

		mockMvc.perform(get("/api/v1/rewards/{customerId}", "custX").accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.customerId", is("custX"))).andExpect(jsonPath("$.totalPoints", is(75)))
				// month keys serialize as strings like "SEPTEMBER"
				.andExpect(jsonPath("$.monthlyPoints.SEPTEMBER", is(75)));
	}

}
