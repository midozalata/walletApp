package com.monsters.sharedLib.BankXMLRequest.dto.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;

@Data
public class ReceiverInfoDto {
	@JacksonXmlProperty(localName = "BankCode")
	private String bankCode;

	@JacksonXmlProperty(localName = "AccountNumber")
	private String accountNumber;

	@JacksonXmlProperty(localName = "BeneficiaryName")
	private String beneficiaryName;

}
