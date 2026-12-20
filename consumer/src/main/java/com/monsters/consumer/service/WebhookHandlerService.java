package com.monsters.consumer.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.monsters.consumer.util.parser.WebhookParser;
import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;
import com.monsters.consumer.util.parser.properties.WebhookProperties;
import com.monsters.sharedLib.BankXMLRequest.dto.WebhookPayload;
import com.monsters.sharedLib.BankXMLRequest.dto.xml.BankRequestXMLDto;

@Service
public class WebhookHandlerService {

	Logger logger = LoggerFactory.getLogger(WebhookHandlerService.class);

	private final List<WebhookParser> parsers;
	private final WebhookProperties props;

	public WebhookHandlerService(WebhookProperties props, List<WebhookParser> parsers) {
		this.parsers = parsers;
		this.props = props;
	}

	public void handleWebhook(WebhookPayload payload) {
		switch (payload.eventType()) {
		case "client.moneyReceive":
			BankRequestXMLDto dtoReceived = payload.message();
			BankFormat format = resolveFormat(dtoReceived);
			List<ParsedTransaction> transactions = parse(format, dtoReceived);
			logger.info("Parsed {} transaction(s) from {} webhook", transactions.size(), transactions.get(0));
			break;
		default:
			logger.warn("Received an unknown event type: {}", payload.eventType());
			break;
		}
	}

	public List<ParsedTransaction> parse(BankFormat format, String payload) {
		return withDefaultCurrency(parserFor(format).parse(payload));
	}

	public List<ParsedTransaction> parse(BankFormat format, BankRequestXMLDto payload) {
		System.out.println("incoming format: "+format);
		return withDefaultCurrency(parserFor(format).parse(payload));
	}

	private List<ParsedTransaction> withDefaultCurrency(List<ParsedTransaction> transactions) {
		return transactions.stream()
				.map(tx -> tx.currency() != null ? tx
						: new ParsedTransaction(tx.reference(), tx.amount(), tx.date(), props.getDefaultCurrency(),
								tx.extras()))
				.toList();
	}

	private WebhookParser parserFor(BankFormat format) {
		return parsers.stream()
				.filter(candidate -> candidate.supports() == format)
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("No webhook parser configured for " + format));
	}

	private BankFormat resolveFormat(BankRequestXMLDto payload) {
		if (payload == null || payload.getBankFormat() == null || payload.getBankFormat().isBlank()) {
			return props.getBankFormat();
		}
		for (BankFormat format : BankFormat.values()) {
			if (format.name().equalsIgnoreCase(payload.getBankFormat().trim())) {
				return format;
			}
		}
		throw new IllegalArgumentException("Unsupported bank format: " + payload.getBankFormat());
	}

}