package com.charter.rewards.entity;

import java.time.LocalDate;

import com.charter.rewards.service.impl.PurchaseTransactionsImpl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "transaction")
public class Transaction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Customer ID must not be blank")
	@Column(name = "customer_id", nullable = false)
	private String customerId;

	@Column(nullable = false)
	private LocalDate date;

	@Min(value = 0, message = "Amount must be positive")
	@Column(nullable = false)
	private double amount;

	@Column(nullable = false)
	private double rewards;

	public Transaction() {
		super();
	}

	public Transaction(@NotBlank(message = "Customer ID must not be blank") String customerId, LocalDate date,
			@Min(value = 0, message = "Amount must be positive") double amount) {
		super();
		this.customerId = customerId;
		this.date = date;
		this.amount = amount;
		this.rewards = PurchaseTransactionsImpl.calculatePointsForTransaction(amount);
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
