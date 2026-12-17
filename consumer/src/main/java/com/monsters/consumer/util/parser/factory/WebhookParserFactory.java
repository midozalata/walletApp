package com.monsters.consumer.util.parser.factory;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.monsters.consumer.util.parser.WebhookParser;
import com.monsters.consumer.util.parser.properties.BankFormat;

@Component
public class WebhookParserFactory {
	private final Map<BankFormat, WebhookParser> parsers = new EnumMap<>(BankFormat.class);

	public WebhookParserFactory(List<WebhookParser> allParsers) {
		for (WebhookParser p : allParsers) {
			parsers.put(p.supports(), p);
		}
	}

	public WebhookParser forFormat(BankFormat format) {
		WebhookParser parser = parsers.get(format);
		if (parser == null) {
			throw new IllegalStateException("No parser registered for " + format);
		}
		return parser;
	}
}
