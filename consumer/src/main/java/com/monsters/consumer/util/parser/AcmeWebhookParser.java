package com.monsters.consumer.util.parser;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;

public class AcmeWebhookParser extends AbstractWebhookParser {

	 private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

	    @Override
	    public BankFormat supports() {
	        return BankFormat.ACME;
	    }

	    @Override
	    public List<ParsedTransaction> parse(String payload) {
	        List<ParsedTransaction> out = new ArrayList<>();
	        for (String line : lines(payload)) {
	            out.add(parseLine(line));
	        }
	        return out;
	    }

	    private ParsedTransaction parseLine(String line) {
	        String[] parts = line.split("//", 3);
	        if (parts.length != 3) {
	            throw new IllegalArgumentException(
	                    "Acme line must have 3 '//'-separated parts: " + line);
	        }
	        return new ParsedTransaction(
	                parts[1].trim(),
	                parseAmount(parts[0]),
	                LocalDate.parse(parts[2].trim(), DATE),
	                null,
	                Map.of()
	        );
	    }

}
