package com.monsters.sharedLib.BankXMLRequest.dto.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import lombok.Data;

@Data
public class SenderInfoDto {
	@JacksonXmlProperty(localName = "AccountNumber")
	private String accountNumber;
}
