package com.mynexa.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * API metadata for Swagger UI ({@code /swagger-ui.html}) and the OpenAPI spec ({@code /v3/api-docs}).
 */
@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI myNexaOpenApi() {
		return new OpenAPI().info(new Info()
				.title("MyNexa API")
				.version("v1")
				.description("""
						REST API for MyNexa. Every section lives under /api/v1/<section>.
						Errors use RFC 9457 Problem Details (application/problem+json); validation errors add an
						`errors` map of field -> message. Dates are ISO-8601 (yyyy-MM-dd)."""));
	}
}
