package com.charter.rewards.service.impl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.charter.rewards.entity.Transaction;
import com.charter.rewards.entity.dto.TransactionResponse;
import com.charter.rewards.exception.ResourceNotFoundException;
import com.charter.rewards.model.PurchaseTransaction;
import com.charter.rewards.repository.TransactionRepository;

class PurchaseTransactionsImplTest {

	@Mock
	private TransactionRepository mockTransactionRepository;

	@InjectMocks
	private PurchaseTransactionsImpl purchaseTransactionsImpl;
	
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

	private PurchaseTransaction req(String cust, String date, double amount) {
		PurchaseTransaction p = new PurchaseTransaction();
		p.setCustomerId(cust);
		p.setDate(LocalDate.parse(date));
		p.setAmount(amount);
		return p;
	}

	private Transaction entity(Long id, String cust, String date, double amount, double rewards) {
		Transaction t = new Transaction();
		t.setId(id);
		t.setCustomerId(cust);
		t.setDate(LocalDate.parse(date));
		t.setAmount(amount);
		t.setRewards(rewards);
		return t;
	}

	@Nested
	class CalculatePoints {
		@Test
		@DisplayName("amount < 50 → 0 points")
		void below50() {
			double pts = PurchaseTransactionsImpl.calculatePointsForTransaction(49.99);
			assertThat(pts, is(0.0));
		}

		@Test
		@DisplayName("amount between 50 and 100 → $above50 * 1")
		void between50and100() {
			double pts = PurchaseTransactionsImpl.calculatePointsForTransaction(75.49);
			assertThat(pts, is(25.0));
		}

		@Test
		@DisplayName("amount > 100 → 50 + 2 * ($over100)")
		void above100() {
			double pts = PurchaseTransactionsImpl.calculatePointsForTransaction(120.25);
			assertThat(pts, is(90.0));
		}
	}

	@Test
	@DisplayName("processTransaction saves and returns mapped response with calculated rewards")
	void processTransaction_ok() {
		PurchaseTransaction body = req("cust101", "2025-08-29", 120.0);
		when(mockTransactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
			Transaction t = inv.getArgument(0);
			t.setId(1L);
			return t;
		});

		TransactionResponse resp = purchaseTransactionsImpl.processTransaction(body);

		assertThat(resp.getId(), is(1L));
		assertThat(resp.getCustomerId(), is("cust101"));
		assertThat(resp.getAmount(), is(120.0));
		assertThat(resp.getRewards(), is(90.0));
		assertThat(resp.getDate(), is(LocalDate.parse("2025-08-29")));
	}

	@Test
	@DisplayName("processTransactions saves a list and returns mapped responses")
	void processTransactions_ok() {
		List<PurchaseTransaction> input = List.of(req("c1", "2025-08-01", 80.0), req("c2", "2025-08-02", 130.0));
		when(mockTransactionRepository.saveAll(anyList())).thenAnswer(inv -> {
			@SuppressWarnings("unchecked")
			List<Transaction> list = (List<Transaction>) inv.getArgument(0);
			long id = 10L;
			for (Transaction t : list)
				t.setId(id++);
			return list;
		});

		List<TransactionResponse> result = purchaseTransactionsImpl.processTransactions(input);

		assertThat(result, hasSize(2));
		assertThat(result.get(0).getRewards(), is(30.0));
		assertThat(result.get(1).getRewards(), is(110.0));
		assertThat(result.get(0).getId(), is(10L));
		assertThat(result.get(1).getId(), is(11L));
	}

	@Test
	@DisplayName("fetchAllTransactions maps all entities to responses")
	void fetchAll_ok() {
		List<Transaction> rows = new ArrayList<>();
		rows.add(entity(1L, "c1", "2025-07-01", 70.0, 20.0));
		rows.add(entity(2L, "c2", "2025-07-02", 150.0, 150.0));

		when(mockTransactionRepository.findAll()).thenReturn(rows);

		List<TransactionResponse> got = purchaseTransactionsImpl.fetchAllTransactions();

		assertThat(got, hasSize(2));
		assertThat(got.get(0).getCustomerId(), is("c1"));
		assertThat(got.get(1).getRewards(), is(150.0));
	}

	@Test
	@DisplayName("updateTransaction finds, mutates, recalculates, and saves")
	void update_ok() {
		Long id = 5L;

		Transaction existing = entity(id, "cX", "2025-07-10", 50.0, 0.0);
		when(mockTransactionRepository.findById(eq(id))).thenReturn(Optional.of(existing));
		when(mockTransactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

		PurchaseTransaction update = req("cNEW", "2025-08-01", 140.0);

		TransactionResponse updated = purchaseTransactionsImpl.updateTransaction(id, update);

		assertThat(updated.getId(), is(id));
		assertThat(updated.getCustomerId(), is("cNEW"));
		assertThat(updated.getDate(), is(LocalDate.parse("2025-08-01")));
		assertThat(updated.getAmount(), is(140.0));
		assertThat(updated.getRewards(), is(130.0));
	}

	@Test
	void getById_ok() {
		Transaction row = entity(42L, "cZ", "2025-08-05", 80.0, 30.0);
		when(mockTransactionRepository.findById(42L)).thenReturn(Optional.of(row));

		TransactionResponse r = purchaseTransactionsImpl.getTransactionById(42L);

		assertThat(r.getId(), is(42L));
		assertThat(r.getCustomerId(), is("cZ"));
	}

	@Test
	void getById_notFound() {
		when(mockTransactionRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> purchaseTransactionsImpl.getTransactionById(99L));
	}

	@Test
	void getByCustomerId_ok() {
		List<Transaction> rows = List.of(entity(1L, "cust101", "2025-07-01", 70, 20),
				entity(2L, "cust101", "2025-07-02", 130, 110));
		when(mockTransactionRepository.findByCustomerId("cust101")).thenReturn(rows);

		List<TransactionResponse> out = purchaseTransactionsImpl.getTransactionByCustomerId("cust101");
		assertThat(out, hasSize(2));
		assertThat(out.get(0).getCustomerId(), is("cust101"));
	}

	@Test
	void getByCustomerId_empty() {
		when(mockTransactionRepository.findByCustomerId("none")).thenReturn(List.of());
		List<TransactionResponse> out = purchaseTransactionsImpl.getTransactionByCustomerId("none");
		assertThat(out, hasSize(0));
	}

	@Test
	void delete_ok() {
		when(mockTransactionRepository.existsById(7L)).thenReturn(true);
		when(mockTransactionRepository.findById(7L))
				.thenReturn(Optional.of(entity(7L, "cZ", "2025-08-05", 80.0, 30.0)));
		purchaseTransactionsImpl.deleteTransactionById(7L);
		verify(mockTransactionRepository).deleteById(7L);
	}

	@Test
	void delete_notFound() {
		when(mockTransactionRepository.findById(7L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> purchaseTransactionsImpl.deleteTransactionById(7L));
	}

}
