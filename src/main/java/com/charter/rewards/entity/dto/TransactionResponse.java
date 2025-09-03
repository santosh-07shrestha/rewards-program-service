package com.charter.rewards.entity.dto;

import java.time.LocalDate;

public class TransactionResponse {
	private Long id;
	private String customerId;
	private LocalDate date;
	private double amount;
	private double rewards;

	public TransactionResponse() {
		super();
	}

	public TransactionResponse(Long id, String customerId, LocalDate date, double amount, double rewards) {
		super();
		this.id = id;
		this.customerId = customerId;
		this.date = date;
		this.amount = amount;
		this.rewards = rewards;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public double getRewards() {
		return rewards;
	}

	public void setRewards(double rewards) {
		this.rewards = rewards;
	}

}
