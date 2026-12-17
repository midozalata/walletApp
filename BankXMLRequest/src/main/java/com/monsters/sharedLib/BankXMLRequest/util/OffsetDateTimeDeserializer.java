package com.monsters.sharedLib.BankXMLRequest.util;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

public class OffsetDateTimeDeserializer extends JsonDeserializer<OffsetDateTime> {

	private static final DateTimeFormatter FMT =
	        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ssX");
	@Override
	public OffsetDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException {
		 String raw = p.getText().trim();
	        return OffsetDateTime.parse(raw, FMT);
	}

}
