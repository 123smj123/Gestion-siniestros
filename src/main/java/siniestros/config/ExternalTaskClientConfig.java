package siniestros.config;

import org.camunda.bpm.client.ExternalTaskClient;

import siniestros.util.Config;

public class ExternalTaskClientConfig {
	private static final String CAMUNDA_URL = Config.get(CAMUNDA_REST_URL, "http://localhost:8080/engine-rest");//"http://localhost:8080/engine-rest";
	
	public static ExternalTaskClient createClient() {
		return ExternalTaskClient.create()
				.baseUrl(CAMUNDA_URL)
				.asyncResponseTimeout(10000)
				.build();
	}
}
