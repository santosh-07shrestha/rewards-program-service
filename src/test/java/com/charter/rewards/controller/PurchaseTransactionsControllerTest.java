package com.charter.rewards.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.charter.rewards.entity.dto.TransactionResponse;
import com.charter.rewards.model.PurchaseTransaction;
import com.charter.rewards.service.PurchaseTransactionsService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(PurchaseTransactionsController.class)
class PurchaseTransactionsControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@SuppressWarnings("removal")
	@MockBean
	private PurchaseTransactionsService mockPurchaseTransactionsService;

	private TransactionResponse txResp(long id, String cust, String date, double amount, double rewards) {
		TransactionResponse r = new TransactionResponse();
		r.setId(id);
		r.setCustomerId(cust);
		r.setDate(LocalDate.parse(date));
		r.setAmount(amount);
		r.setRewards(rewards);
		return r;
	}

	private PurchaseTransaction txReq(String cust, String date, double amount) {
		PurchaseTransaction p = new PurchaseTransaction();
		p.setCustomerId(cust);
		p.setDate(LocalDate.parse(date));
		p.setAmount(amount);
		return p;
	}

	@Test
	@DisplayName("POST /api/v1/purchase-transactions → 200 and body")
	void createTransaction_ok() throws Exception {
		PurchaseTransaction body = txReq("cust101", "2025-08-29", 120.0);
		TransactionResponse saved = txResp(1L, "cust101", "2025-08-29", 120.0, 90.0);

		Mockito.when(mockPurchaseTransactionsService.processTransaction(any(PurchaseTransaction.class)))
				.thenReturn(saved);

		mockMvc.perform(post("/api/v1/purchase-transactions").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body))).andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1))).andExpect(jsonPath("$.customerId", is("cust101")))
				.andExpect(jsonPath("$.rewards", is(90.0)));
	}

	@Test
	@DisplayName("POST /api/v1/purchase-transactions/bulk → 200 and list")
	void createTransactions_bulk_ok() throws Exception {
		List<PurchaseTransaction> req = List.of(txReq("cust101", "2025-08-01", 80.0),
				txReq("cust102", "2025-08-02", 130.0));
		List<TransactionResponse> resp = List.of(txResp(10L, "cust101", "2025-08-01", 80.0, 30.0),
				txResp(11L, "cust102", "2025-08-02", 130.0, 110.0));

		Mockito.when(mockPurchaseTransactionsService.processTransactions(anyList())).thenReturn(resp);

		mockMvc.perform(post("/api/v1/purchase-transactions/bulk").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req))).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[1].customerId", is("cust102")));
	}

	@Test
	@DisplayName("GET /api/v1/purchase-transactions → 200 and list")
	void listTransactions_ok() throws Exception {
		List<TransactionResponse> all = List.of(txResp(1L, "cust101", "2025-08-01", 70.0, 20.0),
				txResp(2L, "cust102", "2025-08-02", 150.0, 150.0));

		Mockito.when(mockPurchaseTransactionsService.fetchAllTransactions()).thenReturn(all);

		mockMvc.perform(get("/api/v1/purchase-transactions")).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].customerId", is("cust101")));
	}

	@Test
	@DisplayName("PUT /api/v1/purchase-transactions/{id} → 200 and updated body")
	void updateTransaction_ok() throws Exception {
		long id = 5L;
		PurchaseTransaction update = txReq("cust777", "2025-08-10", 200.0);
		TransactionResponse updated = txResp(id, "cust777", "2025-08-10", 200.0, 250.0);

		Mockito.when(mockPurchaseTransactionsService.updateTransaction(eq(id), any(PurchaseTransaction.class)))
				.thenReturn(updated);

		mockMvc.perform(put("/api/v1/purchase-transactions/{id}", id).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(update))).andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is((int) id))).andExpect(jsonPath("$.customerId", is("cust777")))
				.andExpect(jsonPath("$.rewards", is(250.0)));
	}

	@Test
	@DisplayName("GET /api/v1/purchase-transactions/{id} → 200 and body")
	void getTransactionById_ok() throws Exception {
		long id = 9L;
		Mockito.when(mockPurchaseTransactionsService.getTransactionById(id))
				.thenReturn(txResp(id, "custA", "2025-08-15", 90.0, 40.0));

		mockMvc.perform(get("/api/v1/purchase-transactions/{id}", id)).andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is((int) id))).andExpect(jsonPath("$.customerId", is("custA")));
	}

	@Test
	@DisplayName("GET /api/v1/purchase-transactions/customer/{customerId} → 200 and list")
	void getTransactionsByCustomerId_ok() throws Exception {
		String customerId = "cust101";
		List<TransactionResponse> resp = List.of(txResp(1L, customerId, "2025-08-01", 70.0, 20.0),
				txResp(2L, customerId, "2025-08-02", 130.0, 110.0));

		Mockito.when(mockPurchaseTransactionsService.getTransactionByCustomerId(customerId)).thenReturn(resp);

		mockMvc.perform(get("/api/v1/purchase-transactions/customer/{customerId}", customerId))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].customerId", is(customerId)));
	}

	@Test
	@DisplayName("DELETE /api/v1/purchase-transactions/{id} → 200 and body")
	void deleteById_ok() throws Exception {
		long id = 3L;
		Mockito.when(mockPurchaseTransactionsService.deleteTransactionById(id))
				.thenReturn(txResp(id, "custZ", "2025-08-01", 50.0, 0.0));

		mockMvc.perform(delete("/api/v1/purchase-transactions/{id}", id)).andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is((int) id)));
	}
}