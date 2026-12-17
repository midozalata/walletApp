package com.monsters.consumer.util.parser.properties;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record ParsedTransaction(String reference, BigDecimal amount, LocalDate date, String currency,
		Map<String, String> extras) {
}
