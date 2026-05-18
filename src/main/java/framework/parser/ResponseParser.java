package framework.parser;

import framework.constants.ContextKeys;
import framework.context.ScenarioContext;
import framework.models.ObjectRequest;
import framework.utils.JsonPathHelper;
import io.restassured.response.Response;

import java.util.List;

public class ResponseParser {

    public Response lastResponse() {
        return ScenarioContext.get(ContextKeys.LAST_RESPONSE, Response.class);
    }

    public Response firstResponse() {
        return ScenarioContext.get(ContextKeys.FIRST_RESPONSE, Response.class);
    }

    public Response secondResponse() {
        return ScenarioContext.get(ContextKeys.SECOND_RESPONSE, Response.class);
    }

    public int statusCode() {
        return lastResponse().getStatusCode();
    }

    public long responseTimeMs() {
        return lastResponse().getTime();
    }

    public String value(String jsonPath) {
        return JsonPathHelper.readAsString(lastResponse(), jsonPath);
    }

    public Object rawValue(String jsonPath) {
        return JsonPathHelper.read(lastResponse(), jsonPath);
    }

    public List<Object> list(String jsonPath) {
        return JsonPathHelper.readList(lastResponse(), jsonPath);
    }

    public ObjectRequest lastRequestPayload() {
        return ScenarioContext.get(ContextKeys.LAST_REQUEST_PAYLOAD, ObjectRequest.class);
    }
}
