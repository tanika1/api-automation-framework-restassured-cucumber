package framework.utils;

import framework.config.ApiSecrets;
import framework.config.FrameworkConfig;
import framework.constants.FrameworkConstants;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecificationBuilder {

    private RequestSpecificationBuilder() {
    }

    public static RequestSpecification build() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.getBaseUrl())
                .setAccept(ContentType.JSON);

        ApiSecrets.apiKey().ifPresent(key ->
                builder.addHeader(FrameworkConstants.API_KEY_HEADER, key));

        return builder.build();
    }
}
