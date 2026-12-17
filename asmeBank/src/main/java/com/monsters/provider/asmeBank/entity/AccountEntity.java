package com.monsters.provider.asmeBank.entity;

import java.math.BigDecimal;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(name = "account")
@NoArgsConstructor
@Data
public class AccountEntity {

	public AccountEntity(long id) {
		this.accountId = id;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long accountId;

	@Column(name = "account_Number")
	private String accountNumber;

	@Column(name = "bank_code")
	private String bankCode;

	@Column
	private String currency;
	
	@Column
	private BigDecimal balance;
	
	@Column(name = "created_At")
	private Date createdAt;

}
