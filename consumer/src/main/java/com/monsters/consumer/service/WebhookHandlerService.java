package com.monsters.consumer.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.monsters.consumer.util.parser.factory.WebhookParserFactory;
import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;
import com.monsters.consumer.util.parser.properties.WebhookProperties;
import com.monsters.sharedLib.BankXMLRequest.dto.WebhookPayload;

@Service
public class WebhookHandlerService {

	private final WebhookParserFactory factory;
	private final WebhookProperties props;

	public WebhookHandlerService(WebhookParserFactory factory, WebhookProperties props) {
		this.factory = factory;
		this.props = props;
	}

	public void webhookHandlerService() {

//		switch (payload.eventType()) {
//		case "client.moneyReceive":
//
//			XmlMapper xmlMapper=new XmlMapper();
//			xmlMapper.writeValueAsString(payload.message());
//			logger.info("A client has received money {}", payload.message());
//			// Add logic to handle user deletion
//			break;
//		default:
//			logger.warn("Received an unknown event type: {}", payload.eventType());
//			break;
//		}
	}

	public List<ParsedTransaction> handleDefault(String payload) {
		return parse(props.getBankFormat(), payload);
	}

	public List<ParsedTransaction> parse(BankFormat format, String payload) {

		List<ParsedTransaction> transactions = factory.forFormat(format).parse(payload);
		// Fill in default currency where the bank didn't send one
		return transactions.stream()
				.map(tx -> tx.currency() != null ? tx
						: new ParsedTransaction(tx.reference(), tx.amount(), tx.date(), props.getDefaultCurrency(),
								tx.extras()))
				.toList();
	}

	public void handleWebhook1(WebhookPayload payload) throws JsonProcessingException {
		XmlMapper mapper = new XmlMapper();
		mapper.registerModule(new JavaTimeModule());

		String body = mapper.writeValueAsString(payload.message());
		System.out.println("handleWebhook1: " + body);

	}

}
