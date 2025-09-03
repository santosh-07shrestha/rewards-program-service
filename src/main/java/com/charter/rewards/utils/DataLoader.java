package com.charter.rewards.utils;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.charter.rewards.entity.Transaction;
import com.charter.rewards.repository.TransactionRepository;

@Component
public class DataLoader implements CommandLineRunner {

	private final TransactionRepository transactionRepository;

	public DataLoader(TransactionRepository transactionRepository) {
		this.transactionRepository = transactionRepository;
	}

	@Override
	public void run(String... args) throws Exception {
		seeding();
	}

	private void seeding() {
		transactionRepository.saveAll(List.of(new Transaction("Galaxy02", LocalDate.now().minusDays(2), 45.00),
				new Transaction("Galaxy02", LocalDate.now().minusDays(5), 75.50),
				new Transaction("Orbit03", LocalDate.now().minusDays(10), 120.00),
				new Transaction("Orbit03", LocalDate.now().minusDays(15), 99.99),
				new Transaction("Orbit03", LocalDate.now().minusDays(20), 200.00),
				new Transaction("Pulse06", LocalDate.now().minusDays(25), 54.25),
				new Transaction("Quest07", LocalDate.now().minusDays(30), 88.75),
				new Transaction("Shine08", LocalDate.now().minusDays(35), 130.00),
				new Transaction("Perk09", LocalDate.now().minusDays(40), 67.00),
				new Transaction("Vibe10", LocalDate.now().minusDays(45), 101.50),
				new Transaction("Zen11", LocalDate.now().minusDays(50), 35.75),
				new Transaction("Elite12", LocalDate.now().minusDays(55), 150.00),
				new Transaction("Prime13", LocalDate.now().minusDays(60), 82.20),
				new Transaction("Star14", LocalDate.now().minusDays(65), 220.40),
				new Transaction("Aura17", LocalDate.now().minusDays(70), 59.95),
				new Transaction("Glow16", LocalDate.now().minusDays(75), 140.00),
				new Transaction("Aura17", LocalDate.now().minusDays(80), 105.35)));
	}

}
