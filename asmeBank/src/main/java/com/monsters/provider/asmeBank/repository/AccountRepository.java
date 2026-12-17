package com.monsters.provider.asmeBank.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.monsters.provider.asmeBank.entity.AccountEntity;



@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Integer> {

//	List<AccountEntity> findByCustomerId(int customerId);
//
//	public AccountEntity findByAccountId(long accountId);

	public AccountEntity findByAccountNumber(String accountNumber);

//	@Lock(LockModeType.PESSIMISTIC_WRITE)
//	@QueryHints({
//	    @QueryHint(
//	        name = "jakarta.persistence.lock.timeout",
//	        value = "300"
//	    )
//	})
//	@Query("SELECT a FROM Account a WHERE a.accountId = :id")
//	public Account findByAccountIdForUpdate(@Param("id") long accountId);
//
//	@Lock(LockModeType.PESSIMISTIC_WRITE)
//	@QueryHints({
//	    @QueryHint(
//	        name = "jakarta.persistence.lock.timeout",
//	        value = "300"
//	    )
//	})
//	@Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber")
//	public Account findByAccountNumberForUpdate(@Param("accountNumber") String accountNumber);

}
