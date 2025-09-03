package com.charter.rewards.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.charter.rewards.model.RewardsSummary;
import com.charter.rewards.service.RewardsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;

@RestController
@Tag(name = "Rewards", description = "Rewards calculator")
@RequestMapping(value = "/api/v1/rewards", produces = MediaType.APPLICATION_JSON_VALUE)
public class RewardsController {

	private final RewardsService rewardsService;

	public RewardsController(RewardsService rewardsService) {
		this.rewardsService = rewardsService;
	}

	@GetMapping
	@Operation(summary = "Retrieve rewards summary for all existing customers", description = "Returns monthly and total reward points for each existing customer")
	@ApiResponse(responseCode = "200", description = "Reward summaries retrieved successfully", content = @Content(array = @ArraySchema(schema = @Schema(implementation = RewardsSummary.class))))
	public ResponseEntity<List<RewardsSummary>> getAllRewards() {
		return new ResponseEntity<>(rewardsService.getAllRewards(), HttpStatus.OK);
	}

	@GetMapping("/{customerId}")
	@Operation(summary = "Retrieve reward summary for a specific customer", description = "Returns monthly and total reward points for the given customerId.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reward summary retrieved", content = @Content(schema = @Schema(implementation = RewardsSummary.class))),
			@ApiResponse(responseCode = "400", description = "Invalid customerId supplied"),
			@ApiResponse(responseCode = "404", description = "Customer not found") })
	public ResponseEntity<RewardsSummary> getRewardsByCustomer(
			@PathVariable @NotBlank(message = "Customer ID must not be blank") String customerId) {
		return new ResponseEntity<>(rewardsService.getRewardsByCustomerId(customerId), HttpStatus.OK);
	}

}
