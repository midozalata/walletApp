package com.monsters.sharedLib.BankXMLRequest.dto.xml;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import jakarta.xml.bind.annotation.XmlTransient;
import lombok.Data;

@Component
@JacksonXmlRootElement(localName = "BankRequest")
@Data
public class BankRequestXMLDto {

	@JacksonXmlProperty(localName = "TransferInfo")
	private TransferInfoDto transferInfo;

	@JacksonXmlProperty(localName = "SenderInfo")
	private SenderInfoDto senderInfo;

	@JacksonXmlProperty(localName = "ReceiverInfo")
	private ReceiverInfoDto receiverInfo;

	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	@JacksonXmlProperty(localName = "Notes")
	private NotesDto notes;

	@JacksonXmlProperty(localName = "PaymentType")
	private String paymentType;

	@JacksonXmlProperty(localName = "ChargeDetails")
	private String chargeDetails;

	// to make it present if its value not equal "SHA"
	@JacksonXmlProperty(localName = "ChargeDetails")
	@JsonInclude(JsonInclude.Include.NON_NULL)
	public String getChargeDetailsForXml() {
		return "SHA".equals(chargeDetails) ? null : chargeDetails;
	}

	// to make it present if its value is other than 99.
	@JacksonXmlProperty(localName = "PaymentType")
	@JsonInclude(JsonInclude.Include.NON_NULL)
	public String getPaymentTypeForXml() {
		return paymentType.equals("99") ? null : paymentType;
	}
	
	 @XmlTransient
	 private String bankFormat;
	
}
