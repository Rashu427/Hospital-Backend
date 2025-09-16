package com.nexdew.sum.healthcare.config;

import lombok.val;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.*;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Configuration
@EnableSwagger2
public class SwaggerConfig {

	public static final String AUTHORIZATION_HEADER="Authorization";

	private ApiKey apiKeys() {
		return new ApiKey("JWT",AUTHORIZATION_HEADER,"password");
	}

	private List<SecurityContext> securityContext(){
		return Arrays.asList(SecurityContext.builder()
				.securityReferences(securityRefrence()).build());
	}

	private List<SecurityReference> securityRefrence(){
		AuthorizationScope scope = new AuthorizationScope("global","accessEverything");
		return Arrays.asList(new SecurityReference("JWT",new AuthorizationScope[] {scope}));
	}

	@Bean
	public Docket api() {
		return new Docket(DocumentationType.SWAGGER_2).apiInfo(getInfo())
				.securityContexts(securityContext())
				.globalOperationParameters(globalParameterList())
				.securitySchemes(Arrays.asList(apiKeys()))
				.select().apis(RequestHandlerSelectors.any()).paths(PathSelectors.any()).build();
	}

	private List<Parameter> globalParameterList() {
		val authTokenHeader =
				new ParameterBuilder()
						.name("x-auth-token") // name of the header
						.modelRef(new ModelRef("string")) // data-type of the header
						.required(true) // required/optional
						.parameterType("header") // for query-param, this value can be 'query'
						.description("Basic Auth Token")
						.build();

		return Collections.singletonList(authTokenHeader);
	}

	private ApiInfo getInfo() {
		Contact contact = new Contact("Nexdew Technologies", "http://nexdew.com", "info@nexdew.com");
		String termsOfServiceUrl = "Multiple services are provide";
		return new ApiInfo("Healthcare Application : Backend Course","This project is developed by Nexdew Technologies", "1.0", termsOfServiceUrl, contact, "License of Api", "Api license URL", Collections.emptyList());
	}

}

