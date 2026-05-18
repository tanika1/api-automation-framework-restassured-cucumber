package stepdefinitions;

import actions.ObjectApiActions;
import assertions.ObjectAssertions;
import framework.constants.ContextKeys;
import framework.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.Map;

public class ObjectLifecycleSteps {

    private static final String NAME = "name";
    private static final String NAME_PREFIX = "namePrefix";

    private final ObjectApiActions objectApiActions;
    private final ObjectAssertions objectAssertions;

    public ObjectLifecycleSteps(ObjectApiActions objectApiActions,
                                ObjectAssertions objectAssertions) {
        this.objectApiActions = objectApiActions;
        this.objectAssertions = objectAssertions;
    }

    @When("the user creates a new object with")
    public void theUserCreatesNewObjectWith(DataTable table) {
        Map<String, String> fields = table.asMap(String.class, String.class);
        objectApiActions.createObjectWithGeneratedName(requireField(fields, NAME_PREFIX),
                dataFieldsExcluding(fields, NAME_PREFIX));
    }

    @When("the user creates an object without a name with")
    public void theUserCreatesObjectWithoutNameWith(DataTable table) {
        objectApiActions.createObjectWithoutName(dataFields(table.asMap(String.class, String.class)));
    }

    @When("the user creates an object with an empty payload")
    public void theUserCreatesObjectWithEmptyPayload() {
        objectApiActions.createEmptyObject();
    }

    @When("the user creates an object with")
    public void theUserCreatesObjectWith(DataTable table) {
        Map<String, String> fields = table.asMap(String.class, String.class);
        objectApiActions.createObjectWithName(requireField(fields, NAME), dataFieldsExcluding(fields, NAME));
    }

    @When("the user retrieves the created object")
    public void theUserRetrievesCreatedObject() {
        objectApiActions.fetchCreatedObject();
    }

    @When("the user updates the created object with")
    public void theUserUpdatesCreatedObjectWith(DataTable table) {
        Map<String, String> updateFields = table.asMap(String.class, String.class);
        objectApiActions.updateCreatedObject(requireField(updateFields, NAME), dataFieldsExcluding(updateFields, NAME));
    }

    @When("the user updates object with id {string} with")
    public void theUserUpdatesObjectWithIdWith(String objectId, DataTable table) {
        Map<String, String> updateFields = table.asMap(String.class, String.class);
        objectApiActions.updateObjectById(objectId, requireField(updateFields, NAME),
                dataFieldsExcluding(updateFields, NAME));
    }

    @When("the user deletes the created object")
    public void theUserDeletesCreatedObject() {
        objectApiActions.deleteCreatedObject();
    }

    @When("the user deletes object with id {string}")
    public void theUserDeletesObjectWithId(String objectId) {
        objectApiActions.deleteObjectById(objectId);
    }

    @Then("created object should match request payload")
    public void createdObjectShouldMatchRequestPayload() {
        objectAssertions.assertCreatedObjectMatchesRequest();
    }

    @Then("object should match latest request payload")
    public void objectShouldMatchLatestRequestPayload() {
        objectAssertions.assertCreatedObjectMatchesRequest();
    }

    @Then("created object should have an id")
    public void createdObjectShouldHaveId() {
        objectAssertions.assertCreatedObjectHasId();
    }

    @Then("delete confirmation should reference created object id")
    public void deleteConfirmationShouldReferenceCreatedObjectId() {
        String objectId = ScenarioContext.get(ContextKeys.CREATED_OBJECT_ID, String.class);
        objectAssertions.assertDeleteMessageContainsObjectId(objectId);
    }

    @Then("retrieved object name should be {string}")
    public void retrievedObjectNameShouldBe(String expectedName) {
        objectAssertions.assertObjectName(expectedName);
    }

    private Map<String, Object> dataFields(Map<String, String> fields) {
        Map<String, Object> data = new LinkedHashMap<>();
        fields.forEach((key, value) -> data.put(key, typedValue(value)));
        return data;
    }

    private Map<String, Object> dataFieldsExcluding(Map<String, String> fields, String excludedKey) {
        Map<String, Object> data = new LinkedHashMap<>();
        fields.forEach((key, value) -> {
            if (!excludedKey.equals(key)) {
                data.put(key, typedValue(value));
            }
        });
        return data;
    }

    private String requireField(Map<String, String> fields, String key) {
        String value = fields.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Required field missing from data table: " + key);
        }
        return value;
    }

    private Object typedValue(String value) {
        if (value == null) {
            return null;
        }
        if (value.matches("-?\\d+")) {
            return Integer.parseInt(value);
        }
        if (value.matches("-?\\d+\\.\\d+")) {
            return Double.parseDouble(value);
        }
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }
        return value;
    }
}
