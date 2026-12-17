package com.monsters.provider.asmeBank.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.monsters.provider.asmeBank.entity.TransferEntity;



public interface TransferJpaRepository  extends JpaRepository<TransferEntity, Long> {

    Optional<TransferEntity> findByReference(
            String reference);
    
   @Query("from TransferEntity t where t.sourceAccount.accountNumber=:accountNumber" 
   		+ " or t.destinationAccount.accountNumber=:accountNumber ")
   public List<TransferEntity> getdefaultTransferHistory(@Param("accountNumber") String accoutNumber);
    
}