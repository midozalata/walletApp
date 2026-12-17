package com.monsters.consumer.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.monsters.sharedLib.BankXMLRequest.dto.WebhookPayload;

@RestController
public class WebhookHandler {

	private static final Logger logger = LoggerFactory.getLogger(WebhookHandler.class);

	@PostMapping("/webhook-endpoint")
	public void handleWebhook(@RequestBody WebhookPayload payload, @RequestHeader Map<String, String> headers){
		logger.info("Received a webhook!");
		headers.forEach((key, value) -> logger.info("Header: {} = {}", key, value));
		
		logger.info("Payload: {}", payload);
		// Process the event based on its type
		switch (payload.eventType()) {
		case "client.moneyReceive":
			logger.info("A client has received money {}", payload.message());
			// Add logic to handle user deletion
			break;
		default:
			logger.warn("Received an unknown event type: {}", payload.eventType());
			break;
		}
	}
}
