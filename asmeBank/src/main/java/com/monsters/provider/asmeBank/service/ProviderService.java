package com.monsters.provider.asmeBank.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.monsters.provider.asmeBank.entity.AccountEntity;
import com.monsters.provider.asmeBank.entity.IdempotencyRecordEntity;
import com.monsters.provider.asmeBank.entity.TransferEntity;
import com.monsters.provider.asmeBank.exception.InvalidTransferException;
import com.monsters.provider.asmeBank.repository.AccountRepository;
import com.monsters.provider.asmeBank.repository.IdempotencyRepository;
import com.monsters.provider.asmeBank.repository.TransferJpaRepository;
import com.monsters.sharedLib.BankXMLRequest.dto.WebhookPayload;
import com.monsters.sharedLib.BankXMLRequest.dto.xml.BankRequestXMLDto;
import com.monsters.sharedLib.BankXMLRequest.util.OffsetDateTimeDeserializer;


@Service
public class ProviderService {
	private final RestClient restClient = RestClient.create();

	@Value("${consumerWebhookURL}")
	private String consumerWebhookUrl;

	private final IdempotencyRepository idempotencyRepository;
	private final AccountRepository accountRepository;
	private final TransferJpaRepository transferJpaRepository;
	

	public ProviderService(IdempotencyRepository idempotencyRepository, AccountRepository accountRepository,
			TransferJpaRepository transferJpaRepository) {
		this.idempotencyRepository = idempotencyRepository;
		this.accountRepository = accountRepository;
		this.transferJpaRepository = transferJpaRepository;


	}

	@Transactional(timeout = 10, isolation = Isolation.READ_COMMITTED)
	public void createTransfer(String idempotencyKey, BankRequestXMLDto dto)
			throws InvalidTransferException, AccountNotFoundException {
		String requestHash = hashRequest(dto);
		Optional<IdempotencyRecordEntity> existingRecord = idempotencyRepository.findByIdempotencyKey(idempotencyKey);
		if (existingRecord.isPresent()) {
			IdempotencyRecordEntity record = existingRecord.get();
			System.out.println("existing hash: " + record.getRequestHash());
			System.out.println("incoming hash: " + requestHash);
			if (!record.getRequestHash().equals(requestHash)) {
				throw new InvalidTransferException("Idempotency key already used for a different request");
			}

		}

		IdempotencyRecordEntity idempotencyRecord = existingRecord.orElseGet(IdempotencyRecordEntity::new);
		if (idempotencyRecord.getId() == null) {
			idempotencyRecord = loadIdempotencyRecord(idempotencyKey, requestHash);
			idempotencyRepository.save(idempotencyRecord);

			AccountEntity sourceAccount = accountRepository.findByAccountNumber(dto.getSenderInfo().getAccountNumber());
			AccountEntity destAccount = accountRepository.findByAccountNumber(dto.getReceiverInfo().getAccountNumber());
			TransferEntity entity = loadTransferEntity(sourceAccount, destAccount, dto.getTransferInfo().getAmount(),
					idempotencyKey, dto.getTransferInfo().getCurrency(), "COMPLETED");

			transferJpaRepository.save(entity);
			sourceAccount.setBalance(sourceAccount.getBalance().subtract(dto.getTransferInfo().getAmount()));
			destAccount.setBalance(destAccount.getBalance().add(dto.getTransferInfo().getAmount()));
			accountRepository.save(sourceAccount);
			accountRepository.save(destAccount);

			// send webhook and Parsing Transactions to lines
			dto.getTransferInfo().setReference(idempotencyKey);
			System.out.println("DTO Ref: " + dto.getTransferInfo().getReference());

			sendWebhook("client.moneyReceive", dto);
		}
	}

	public void sendWebhook(String eventType, BankRequestXMLDto message) {
		System.out.println("money.received" + consumerWebhookUrl);
		// sending money and ensure receiving at client (consumer) , and start webhook
		// ........................................
		ObjectMapper mapper = new ObjectMapper();
		JavaTimeModule module = new JavaTimeModule();
		module.addDeserializer(OffsetDateTime.class, new OffsetDateTimeDeserializer());
		mapper.registerModule(module);
		WebhookPayload payload = new WebhookPayload(eventType, message);
		try {
			restClient.post().uri(consumerWebhookUrl).body(payload).retrieve().toBodilessEntity();

			System.out.println("Webhook sent successfully for event: " + eventType);
		} catch (Exception e) {
			System.err.println("Failed to send webhook for event: " + eventType + ". Error: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private String hashRequest(BankRequestXMLDto dto) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			String data = dto.getSenderInfo().getAccountNumber() + dto.getReceiverInfo().getAccountNumber()
					+ dto.getTransferInfo().getAmount();
			byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
			StringBuilder hexString = new StringBuilder();
			for (byte b : hash) {
				String hex = Integer.toHexString(0xff & b);
				if (hex.length() == 1)
					hexString.append('0');
				hexString.append(hex);
			}
			return hexString.toString();
		} catch (Exception e) {
			throw new RuntimeException("Failed to hash request", e);
		}
	}

	public TransferEntity loadTransferEntity(AccountEntity sourceAccount, AccountEntity destAccount, BigDecimal amount,
			String refernce, String currency, String status) {
		TransferEntity entity = new TransferEntity();
		entity.setSourceAccount(sourceAccount);
		entity.setDestinationAccount(destAccount);
		entity.setAmount(amount);
		entity.setCreatedAt(Instant.now());
		entity.setReference(refernce);
		entity.setCurrency(currency);
		entity.setStatus(status);
		return entity;
	}

	public IdempotencyRecordEntity loadIdempotencyRecord(String idempotencyKey, String requestHash) {
		IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
		entity.setIdempotencyKey(idempotencyKey);
		entity.setRequestHash(requestHash);
//		idempotencyRecord.setStatus("PROCESSING");
		return entity;
	}
}
