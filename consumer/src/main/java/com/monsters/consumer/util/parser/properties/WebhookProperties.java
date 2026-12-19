package com.monsters.consumer.util.parser.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@ConfigurationProperties(prefix = "webhook")
@Data
@Component
public class WebhookProperties {

	/** Default bank format when request does not identify one. */
	private BankFormat bankFormat = BankFormat.PAYTECH;

	/** Default currency when the bank payload does not include one. */
	private String defaultCurrency = "SAR";

	private Paths paths = new Paths();

	public static class Paths {
		private String paytech = "/api/webhooks/paytech";
		private String acme = "/api/webhooks/acme";

		public String getPaytech() {
			return paytech;
		}

		public void setPaytech(String paytech) {
			this.paytech = paytech;
		}

		public String getAcme() {
			return acme;
		}

		public void setAcme(String acme) {
			this.acme = acme;
		}
	}

}
