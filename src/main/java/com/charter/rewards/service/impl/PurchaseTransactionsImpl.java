package com.charter.rewards.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.charter.rewards.entity.Transaction;
import com.charter.rewards.entity.dto.TransactionResponse;
import com.charter.rewards.exception.ResourceNotFoundException;
import com.charter.rewards.model.PurchaseTransaction;
import com.charter.rewards.repository.TransactionRepository;
import com.charter.rewards.service.PurchaseTransactionsService;

@Service
public class PurchaseTransactionsImpl implements PurchaseTransactionsService {

	private final TransactionRepository transactionRepository;

	public PurchaseTransactionsImpl(TransactionRepository transactionRepository) {
		this.transactionRepository = transactionRepository;
	}

	@Override
	public TransactionResponse processTransaction(PurchaseTransaction purchaseTransaction) {
		Transaction transaction = new Transaction();
		transaction.setAmount(purchaseTransaction.getAmount());
		transaction.setDate(purchaseTransaction.getDate());
		transaction.setRewards(calculatePointsForTransaction(purchaseTransaction.getAmount()));
		transaction.setCustomerId(purchaseTransaction.getCustomerId());
		Transaction savedTransaction = transactionRepository.save(transaction);
		return toDto(savedTransaction);
	}

	@Override
	public List<TransactionResponse> processTransactions(List<PurchaseTransaction> purchaseTransactionList) {
		List<Transaction> transactions = new ArrayList<>();

		for (PurchaseTransaction purchaseTransaction : purchaseTransactionList) {
			Transaction transaction = new Transaction();
			transaction.setAmount(purchaseTransaction.getAmount());
			transaction.setDate(purchaseTransaction.getDate());
			transaction.setRewards(calculatePointsForTransaction(purchaseTransaction.getAmount()));
			transaction.setCustomerId(purchaseTransaction.getCustomerId());

			transactions.add(transaction);
		}

		List<Transaction> savedAllTransactions = transactionRepository.saveAll(transactions);
		return toDtoList(savedAllTransactions);
	}

	@Override
	public List<TransactionResponse> fetchAllTransactions() {
		List<Transaction> transactionList = transactionRepository.findAll();
		return toDtoList(transactionList);
	}

	@Override
	@Transactional
	public TransactionResponse updateTransaction(Long id, PurchaseTransaction purchaseTransaction) {

		Transaction transaction = transactionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Transaction " + id + " not found"));

		transaction.setAmount(purchaseTransaction.getAmount());
		transaction.setDate(purchaseTransaction.getDate());
		transaction.setCustomerId(purchaseTransaction.getCustomerId());

		transaction.setRewards(calculatePointsForTransaction(purchaseTransaction.getAmount()));

		Transaction saved = transactionRepository.save(transaction);
		return toDto(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public TransactionResponse getTransactionById(Long id) {
		Transaction transaction = transactionRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Transaction " + id + " not found"));
		return toDto(transaction);
	}

	@Override
	public List<TransactionResponse> getTransactionByCustomerId(String customerId) {
		return transactionRepository.findByCustomerId(customerId).stream().map(this::toDto).toList();
	}

	@Override
	@Transactional
	public TransactionResponse deleteTransactionById(Long id) {
		TransactionResponse transactionById = getTransactionById(id);
		if (!transactionRepository.existsById(id)) {
			throw new ResourceNotFoundException("Transaction " + id + " not found");
		}
		transactionRepository.deleteById(id);
		return transactionById;
	}

	public static int calculatePointsForTransaction(double amount) {
		int points = 0;
		if (amount > 100) {
			points += 2 * (int) (amount - 100);
			points += 1 * 50;
		} else if (amount > 50) {
			points += 1 * ((int) amount - 50);
		}
		return points;
	}

	public TransactionResponse toDto(Transaction entity) {
		return new TransactionResponse(entity.getId(), entity.getCustomerId(), entity.getDate(), entity.getAmount(),
				entity.getRewards());
	}

	public List<TransactionResponse> toDtoList(List<Transaction> entities) {
		return entities.stream().map(this::toDto).toList();
	}

}
