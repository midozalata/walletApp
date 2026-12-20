package com.monsters.consumer.util.parser;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.monsters.consumer.util.parser.properties.BankFormat;
import com.monsters.consumer.util.parser.properties.ParsedTransaction;
import com.monsters.sharedLib.BankXMLRequest.dto.xml.BankRequestXMLDto;

@Component
public class AcmeWebhookParser extends AbstractWebhookParser {

	 private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

	    @Override
	    public BankFormat supports() {
	        return BankFormat.ACME;
	    }

	    @Override
	    public List<ParsedTransaction> parse(BankRequestXMLDto payload) {
	        if (payload == null || payload.getTransferInfo() == null) {
	            throw new IllegalArgumentException("Acme webhook must contain transfer information");
	        }

	        var transfer = payload.getTransferInfo();
	        if (transfer.getReference() == null || transfer.getReference().isBlank()) {
	            throw new IllegalArgumentException("Acme transfer reference is blank");
	        }
	        if (transfer.getAmount() == null || transfer.getDate() == null) {
	            throw new IllegalArgumentException("Acme transfer must contain an amount and date");
	        }

	        return List.of(new ParsedTransaction(
	                transfer.getReference().trim(),
	                transfer.getAmount().setScale(2, RoundingMode.UNNECESSARY),
	                transfer.getDate().toLocalDate(),
	                transfer.getCurrency(),
	                Map.of()));
	    }

	    @Override
	    public List<ParsedTransaction> parse(String payload) {
	    	System.out.println("AcmeWebhookParser.parse() called with payload:"+ payload);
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
