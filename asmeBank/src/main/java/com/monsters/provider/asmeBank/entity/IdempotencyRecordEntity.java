package com.monsters.provider.asmeBank.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Entity
@Table(name = "IDEMPOTENCY_RECORD", uniqueConstraints = @UniqueConstraint(name = "UK_IDEMPOTENCY_KEY", columnNames = "IDEMPOTENCY_KEY"))
@Data
public class IdempotencyRecordEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;

	@Column(name = "IDEMPOTENCY_KEY", length = 100, nullable = false)
	private String idempotencyKey;

	@Column(name = "REQUEST_HASH", length = 64, nullable = false)
	private String requestHash;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TRANSFER_ID")
	private TransferEntity transferId;

	@Column(name = "CREATED_AT", nullable = false)
	private LocalDateTime createdAt;

	public IdempotencyRecordEntity() {
	}

	@PrePersist
	protected void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

}