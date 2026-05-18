package assertions;

import framework.constants.ContextKeys;
import framework.constants.ObjectJsonPaths;
import framework.context.ScenarioContext;
import framework.models.ObjectRequest;
import framework.parser.ResponseParser;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;

public class ObjectAssertions {

    private static final String OBJECT_7_EXPECTED_FIELDS =
            "expected/retrieve-object-7-expected-fields.json";
    private static final String SINGLE_OBJECT_RESPONSE_SCHEMA =
            "schemas/single-object-response-schema.json";

    private final ResponseParser parser;
    private final JsonPathAssertions jsonPath;
    private final ResponseAssertions responseAssertions;

    public ObjectAssertions(ResponseParser parser,
                            JsonPathAssertions jsonPath,
                            ResponseAssertions responseAssertions) {
        this.parser = parser;
        this.jsonPath = jsonPath;
        this.responseAssertions = responseAssertions;
    }

    public void assertListIsNotEmpty() {
        jsonPath.assertListNotEmpty(parser.lastResponse(), ObjectJsonPaths.ROOT_LIST);
    }

    public void assertEachObjectHasMandatoryFields() {
        jsonPath.assertEachItemHasFields(parser.lastResponse(), ObjectJsonPaths.ROOT_LIST,
                ObjectJsonPaths.ID, ObjectJsonPaths.NAME);
    }

    public void assertObjectId(String expectedObjectId) {
        jsonPath.assertEquals(parser.lastResponse(), ObjectJsonPaths.ID, expectedObjectId);
    }

    public void assertObjectName(String expectedObjectName) {
        jsonPath.assertEquals(parser.lastResponse(), ObjectJsonPaths.NAME, expectedObjectName);
    }

    public void assertCpuModel(String expectedCpuModel) {
        jsonPath.assertEquals(parser.lastResponse(), ObjectJsonPaths.DATA_CPU_MODEL, expectedCpuModel);
    }

    public void assertOnlyRequestedIdsReturned() {
        String[] expectedIds = ScenarioContext.get(ContextKeys.REQUESTED_OBJECT_IDS, String[].class);
        jsonPath.assertExtractedListEqualsUnordered(parser.lastResponse(), ObjectJsonPaths.LIST_IDS, expectedIds);
    }

    public void assertNullableDataFieldExists() {
        jsonPath.assertListContainsNull(parser.lastResponse(), ObjectJsonPaths.LIST_DATA_NODES);
    }

    public void assertConsistentObjectNameAcrossCalls() {
        Response first = parser.firstResponse();
        Response second = parser.secondResponse();
        String firstName = jsonPath.readAsString(first, ObjectJsonPaths.NAME);
        String secondName = jsonPath.readAsString(second, ObjectJsonPaths.NAME);
        assertThat(secondName)
                .as("Object name inconsistent across calls")
                .isEqualTo(firstName);
    }

    public void assertCreatedObjectMatchesRequest() {
        ObjectRequest request = parser.lastRequestPayload();
        Response response = parser.lastResponse();
        if (request.getName() != null) {
            jsonPath.assertEquals(response, ObjectJsonPaths.NAME, request.getName());
        }
        if (request.getData() != null) {
            request.getData().forEach((key, expectedValue) ->
                    jsonPath.assertEquals(response, dataPath(key), expectedValue));
        }
    }

    public void assertCreatedObjectHasId() {
        jsonPath.assertNotNull(parser.lastResponse(), ObjectJsonPaths.ID, "Created object id");
    }

    public void assertDeleteMessageContainsObjectId(String objectId) {
        jsonPath.assertContains(parser.lastResponse(), ObjectJsonPaths.MESSAGE, objectId);
    }

    public void assertObjectResponseSchema() {
        responseAssertions.assertStatusCode(200);
        Response response = parser.lastResponse();
        jsonPath.assertExists(response, ObjectJsonPaths.ID);
        jsonPath.assertExists(response, ObjectJsonPaths.NAME);
        jsonPath.assertExists(response, ObjectJsonPaths.DATA);
        response.then().assertThat().body(
                io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath(SINGLE_OBJECT_RESPONSE_SCHEMA));
    }

    public void assertResponseMatchesExpectedObject7() {
        jsonPath.assertFieldsMatchResource(parser.lastResponse(), OBJECT_7_EXPECTED_FIELDS);
    }

    public void assertResponseMatchesExpectedResource(String classpathResource) {
        jsonPath.assertFieldsMatchResource(parser.lastResponse(), classpathResource);
    }

    public void assertJsonPathEquals(String path, String expected) {
        jsonPath.assertEquals(parser.lastResponse(), path, expected);
    }

    public void assertJsonPathEquals(String path, Object expected) {
        jsonPath.assertEquals(parser.lastResponse(), path, expected);
    }

    public void assertJsonPathNotNull(String path) {
        jsonPath.assertNotNull(parser.lastResponse(), path, "Value at path");
    }

    private String dataPath(String key) {
        return "data['" + key + "']";
    }
}
