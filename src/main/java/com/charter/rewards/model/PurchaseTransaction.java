package com.charter.rewards.model;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class PurchaseTransaction {

	@NotBlank(message = "Customer ID must not be blank")
	private String customerId;

	private LocalDate date;
	@Min(value = 0, message = "Amount must be positive")

	private double amount;

	public PurchaseTransaction() {
		super();
	}

	public PurchaseTransaction(@NotBlank(message = "Customer ID must not be blank") String customerId, LocalDate date,
			@Min(value = 0, message = "Amount must be positive") double amount) {
		super();
		this.customerId = customerId;
		this.date = date;
		this.amount = amount;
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

}
