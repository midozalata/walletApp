package com.monsters.consumer.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.monsters.consumer.util.parser.factory.WebhookParserFactory;
import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;
import com.monsters.consumer.util.parser.properties.WebhookProperties;

@Service
public class WebhookHandlerService {

	private final WebhookParserFactory factory;
	private final WebhookProperties props;

	public WebhookHandlerService(WebhookParserFactory factory, WebhookProperties props) {
		this.factory = factory;
		this.props = props;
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

}
