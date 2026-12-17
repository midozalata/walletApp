package com.monsters.consumer.util.parser;

import java.util.List;

import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;

public interface WebhookParser {
	BankFormat supports();
	List<ParsedTransaction> parse(String payload);
}
