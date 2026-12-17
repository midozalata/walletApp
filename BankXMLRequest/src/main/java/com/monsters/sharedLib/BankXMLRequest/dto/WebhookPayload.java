package com.monsters.sharedLib.BankXMLRequest.dto;

import com.monsters.sharedLib.BankXMLRequest.dto.xml.BankRequestXMLDto;

public record WebhookPayload(String eventType, BankRequestXMLDto message) {
	
}