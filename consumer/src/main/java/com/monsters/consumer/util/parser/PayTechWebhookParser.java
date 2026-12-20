package com.monsters.consumer.util.parser;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;
import com.monsters.sharedLib.BankXMLRequest.dto.xml.BankRequestXMLDto;

@Component
@Primary
public class PayTechWebhookParser extends AbstractWebhookParser{
	  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
	    private static final int DATE_LENGTH = 8;

	    @Override
	    public BankFormat supports() {
	        return BankFormat.PAYTECH;
	    }

	    @Override
	    public List<ParsedTransaction> parse(BankRequestXMLDto payload) {
	        if (payload == null || payload.getTransferInfo() == null) {
	            throw new IllegalArgumentException("PayTech webhook must contain transfer information");
	        }

	        var transfer = payload.getTransferInfo();
	        if (transfer.getReference() == null || transfer.getReference().isBlank()) {
	            throw new IllegalArgumentException("PayTech transfer reference is blank");
	        }
	        if (transfer.getAmount() == null || transfer.getDate() == null) {
	            throw new IllegalArgumentException("PayTech transfer must contain an amount and date");
	        }

	        Map<String, String> extras = new LinkedHashMap<>();
	        if (payload.getNotes() != null && payload.getNotes().getNote() != null) {
	            for (String note : payload.getNotes().getNote()) {
	                extras.putAll(parseExtras(note));
	            }
	        }

	        return List.of(new ParsedTransaction(
	                transfer.getReference().trim(),
	                transfer.getAmount().setScale(2, RoundingMode.UNNECESSARY),
	                transfer.getDate().toLocalDate(),
	                transfer.getCurrency(),
	                extras));
	    }

	    @Override
	    public List<ParsedTransaction> parse(String payload) {
	    	System.out.println("PayTechWebhookParser.parse() called with payload: " + payload);
	        List<ParsedTransaction> out = new ArrayList<>();
	        for (String line : lines(payload)) {
	            out.add(parseLine(line));
	        }
	        return out;
	    }

	    private ParsedTransaction parseLine(String line) {
	        // Split into at most 3 parts: [date+amount, reference, extras]
	        String[] parts = line.split("#", 3);
	        if (parts.length < 3) {
	            throw new IllegalArgumentException(
	                    "PayTech line must have 3 '#'-separated parts: " + line);
	        }

	        // parts[0] is "20250615156,50" — first 8 chars are date, rest is amount
	        String dateAndAmount = parts[0];
	        if (dateAndAmount.length() <= DATE_LENGTH) {
	            throw new IllegalArgumentException(
	                    "PayTech line has no amount after 8-char date: " + line);
	        }
	        String dateStr = dateAndAmount.substring(0, DATE_LENGTH);
	        String amountStr = dateAndAmount.substring(DATE_LENGTH);

	        String reference = parts[1].trim();
	        Map<String, String> extras = parseExtras(parts[2]);

	        return new ParsedTransaction(
	                reference,
	                parseAmount(amountStr),
	                LocalDate.parse(dateStr, DATE),
	                null,
	                extras
	        );
	    }

	    private Map<String, String> parseExtras(String tail) {
	        Map<String, String> map = new LinkedHashMap<>();
	        if (tail == null || tail.isBlank()) {
	            return map;
	        }
	        String[] tokens = tail.split("/", -1);
	        for (int i = 0; i + 1 < tokens.length; i += 2) {
	            String key = tokens[i].trim();
	            String value = tokens[i + 1].trim();
	            if (!key.isEmpty()) {
	                map.put(key, value);
	            }
	        }
	        return map;
	    }
}
