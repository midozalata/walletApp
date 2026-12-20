package com.monsters.consumer.util.parser;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public abstract class AbstractWebhookParser implements WebhookParser {

	/** Split payload into non-blank trimmed lines. */
	protected List<String> lines(String payload) {
		List<String> result = new ArrayList<>();
		if (payload == null)
			return result;
		for (String line : payload.split("\\R")) {
			String trimmed = line.trim();
			if (!trimmed.isEmpty())
				result.add(trimmed);
		}
		return result;
	}

	/** Bank amounts use comma as decimal separator: "156,50" -> 156.50 */
	protected BigDecimal parseAmount(String raw) {
		if (raw == null || raw.isBlank()) {
			throw new IllegalArgumentException("Amount is blank");
		}
		String normalized = raw.trim().replace(',', '.');
		BigDecimal value = new BigDecimal(normalized);
		// Enforce exactly 2 decimals as the spec says "two decimals"
		return value.setScale(2, RoundingMode.UNNECESSARY);
	}
}
