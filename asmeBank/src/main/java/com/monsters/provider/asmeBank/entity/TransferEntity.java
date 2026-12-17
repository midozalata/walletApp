package com.monsters.provider.asmeBank.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "transfers")
@Data
public class TransferEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "source_account")
	private AccountEntity sourceAccount;

	@ManyToOne
	@JoinColumn(name = "destination_Account")
	private AccountEntity destinationAccount;

	@Column(nullable = false)
	private BigDecimal amount;

	@Column(nullable = false)
	private String currency;
	
	@Column(nullable = false)
	private String status;

	@Column(unique = true)
	private String reference;

	@Column(name = "created_At")
	private Instant createdAt;
}
