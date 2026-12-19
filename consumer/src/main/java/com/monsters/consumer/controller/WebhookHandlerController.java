package com.monsters.consumer.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;

import com.monsters.consumer.service.WebhookHandlerService;
import com.monsters.sharedLib.BankXMLRequest.dto.WebhookPayload;

@RestController
public class WebhookHandlerController {

	private final WebhookHandlerService webhookHandlerService;
	
	
	public WebhookHandlerController(WebhookHandlerService webhookHandlerService) {
		this.webhookHandlerService = webhookHandlerService;
	}

	private static final Logger logger = LoggerFactory.getLogger(WebhookHandlerController.class);

	@PostMapping("/webhook-endpoint")
	public void handleWebhook(@RequestBody WebhookPayload payload, @RequestHeader Map<String, String> headers) throws JsonProcessingException {
		logger.info("Received a webhook!");
		headers.forEach((key, value) -> logger.info("Header: {} = {}", key, value));
		webhookHandlerService.handleWebhook1(payload);
		// Process the event based on its type
		
	}
}
