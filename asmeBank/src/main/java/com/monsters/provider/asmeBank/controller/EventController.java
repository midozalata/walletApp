package com.monsters.provider.asmeBank.controller;

import javax.security.auth.login.AccountNotFoundException;


import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;


import com.monsters.provider.asmeBank.exception.InvalidTransferException;
import com.monsters.provider.asmeBank.service.ProviderService;
import com.monsters.sharedLib.BankXMLRequest.dto.xml.BankRequestXMLDto;

@RestController
public class EventController {
	 private final ProviderService webhookService;
	 
	    public EventController(ProviderService webhookService) {
	        this.webhookService = webhookService;
	    }
	    @PostMapping(value =  "/transfer-money")
	    public String transferMoney(@RequestHeader("Idempotency-Key") String idempotencyKey,@RequestBody BankRequestXMLDto dto) throws AccountNotFoundException, InvalidTransferException {
	        webhookService.createTransfer(idempotencyKey,dto);
	        return "'user.created' webhook sent!";
	    }
	    
}