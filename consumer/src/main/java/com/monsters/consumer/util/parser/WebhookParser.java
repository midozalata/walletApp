package com.monsters.consumer.util.parser;

import java.util.List;

import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;
import com.monsters.sharedLib.BankXMLRequest.dto.xml.BankRequestXMLDto;

public interface WebhookParser {
	BankFormat supports();
	List<ParsedTransaction> parse(String payload);
	List<ParsedTransaction> parse(BankRequestXMLDto payload);
}
