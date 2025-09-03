package com.charter.rewards.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.charter.rewards.entity.dto.TransactionResponse;
import com.charter.rewards.model.PurchaseTransaction;
import com.charter.rewards.service.PurchaseTransactionsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Purchase Transactions", description = "Create and list purchase transactions. Rewards are calculated per transaction.")
@RequestMapping(value = "/api/v1/purchase-transactions", produces = MediaType.APPLICATION_JSON_VALUE)
public class PurchaseTransactionsController {

	private final PurchaseTransactionsService purchaseTransactionsService;

	public PurchaseTransactionsController(PurchaseTransactionsService purchaseTransactionsService) {
		this.purchaseTransactionsService = purchaseTransactionsService;
	}

	@Operation(summary = "Create single transaction", description = "Accepts a single purchase transaction and returns the saved record with calculated rewards.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
			@ApiResponse(responseCode = "500", description = "Server error", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)) })
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<TransactionResponse> createTransaction(
			@Valid @RequestBody PurchaseTransaction purchaseTransaction) {
		return ResponseEntity.ok(purchaseTransactionsService.processTransaction(purchaseTransaction));
	}

	@Operation(summary = "Create multiple transactions (bulk)", description = "Accepts list of purchase transactions and returns all saved records with calculated rewards.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TransactionResponse.class)))),
			@ApiResponse(responseCode = "400", description = "Invalid array or element", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
			@ApiResponse(responseCode = "500", description = "Server error", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)) })
	@PostMapping(value = "/bulk", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<TransactionResponse>> createTransactions(
			@Valid @RequestBody List<@Valid PurchaseTransaction> purchaseTransactionList) {
		return ResponseEntity.ok(purchaseTransactionsService.processTransactions(purchaseTransactionList));
	}

	@Operation(summary = "List all transactions", description = "Returns all stored transactions.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TransactionResponse.class)))) })
	@GetMapping
	public ResponseEntity<List<TransactionResponse>> listTransactions() {
		return ResponseEntity.ok(purchaseTransactionsService.fetchAllTransactions());
	}

	@Operation(summary = "Update single transaction", description = "Update single transaction by ID. Replaces all editable fields and recalculates rewards.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)),
			@ApiResponse(responseCode = "500", description = "Server error", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)) })
	@PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<TransactionResponse> updateTransactionById(@PathVariable Long id,
			@Valid @RequestBody PurchaseTransaction purchaseTransaction) {
		return ResponseEntity.ok(purchaseTransactionsService.updateTransaction(id, purchaseTransaction));
	}

	@Operation(summary = "Get transaction by Id", description = "Retrieve specific transaction by id")
	@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
	@ApiResponse(responseCode = "404", description = "Transaction not found")
	@GetMapping(value = "/{id}")
	public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long id) {
		return ResponseEntity.ok(purchaseTransactionsService.getTransactionById(id));
	}

	@Operation(summary = "List transactions by customerId", description = "Retrieve all transactions for a specific customer by their customerId")
	@ApiResponse(responseCode = "200", description = "OK", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TransactionResponse.class))))
	@GetMapping(value = "/customer/{customerId}")
	public ResponseEntity<List<TransactionResponse>> getTransactionByCustomerId(@PathVariable String customerId) {
		return ResponseEntity.ok(purchaseTransactionsService.getTransactionByCustomerId(customerId));
	}

	@Operation(summary = "Delete transaction by id", description = "Delete specific transaction by id")
	@ApiResponse(responseCode = "200", description = "Deleted")
	@ApiResponse(responseCode = "404", description = "Transaction not found")
	@DeleteMapping("/{id}")
	public ResponseEntity<TransactionResponse> deleteById(@PathVariable Long id) {
		return ResponseEntity.ok(purchaseTransactionsService.deleteTransactionById(id));
	}

}
