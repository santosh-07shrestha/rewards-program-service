package com.charter.rewards.service;

import java.util.List;

import com.charter.rewards.entity.dto.TransactionResponse;
import com.charter.rewards.model.PurchaseTransaction;

public interface PurchaseTransactionsService {

	TransactionResponse processTransaction(PurchaseTransaction purchaseTransaction);

	List<TransactionResponse> processTransactions(List<PurchaseTransaction> purchaseTransactionList);

	List<TransactionResponse> fetchAllTransactions();

	TransactionResponse updateTransaction(Long id, PurchaseTransaction purchaseTransaction);

	TransactionResponse getTransactionById(Long id);

	List<TransactionResponse> getTransactionByCustomerId(String customerId);

	TransactionResponse deleteTransactionById(Long id);

}
