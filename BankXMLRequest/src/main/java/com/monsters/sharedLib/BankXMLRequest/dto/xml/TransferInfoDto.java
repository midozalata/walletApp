package com.monsters.sharedLib.BankXMLRequest.dto.xml;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.monsters.sharedLib.BankXMLRequest.util.OffsetDateTimeDeserializer;

import lombok.Data;

@Data
public class TransferInfoDto {

	@JacksonXmlProperty(localName = "Reference")
	private String reference; // UUID as String — validate separately

	@JacksonXmlProperty(localName = "Date")
	@JsonDeserialize(using = OffsetDateTimeDeserializer.class)
	private OffsetDateTime date;

	@JacksonXmlProperty(localName = "Amount")
	private BigDecimal amount;

	@JacksonXmlProperty(localName = "Currency")
	private String currency; // "SAR"
}
