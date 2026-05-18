package stepdefinitions;

import actions.ObjectApiActions;
import assertions.ObjectAssertions;
import assertions.ResponseAssertions;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class ObjectRetrievalSteps {

    private final ObjectApiActions objectApiActions;
    private final ObjectAssertions objectAssertions;
    private final ResponseAssertions responseAssertions;

    public ObjectRetrievalSteps(ObjectApiActions objectApiActions,
                                ObjectAssertions objectAssertions,
                                ResponseAssertions responseAssertions) {
        this.objectApiActions = objectApiActions;
        this.objectAssertions = objectAssertions;
        this.responseAssertions = responseAssertions;
    }

    @When("the user requests all objects")
    public void theUserRequestsAllObjects() {
        objectApiActions.fetchAllObjects();
    }

    @When("the user retrieves object with id {string}")
    public void theUserRetrievesObjectWithId(String objectId) {
        objectApiActions.fetchObjectById(objectId);
    }

    @When("the user retrieves objects using ids {string}")
    public void theUserRetrievesObjectsUsingIds(String objectIds) {
        objectApiActions.fetchObjectsByIds(objectIds);
    }

    @When("the user retrieves object with id {string} multiple times")
    public void theUserRetrievesObjectMultipleTimes(String objectId) {
        objectApiActions.fetchObjectTwice(objectId);
    }

    @When("the user retrieves object with empty id")
    public void theUserRetrievesObjectWithEmptyId() {
        objectApiActions.fetchObjectById("");
    }

    @Then("objects response should not be empty")
    public void objectsResponseShouldNotBeEmpty() {
        objectAssertions.assertListIsNotEmpty();
    }

    @Then("each object should contain mandatory fields")
    public void eachObjectShouldContainMandatoryFields() {
        objectAssertions.assertEachObjectHasMandatoryFields();
    }

    @Then("object id should be {string}")
    public void objectIdShouldBe(String expectedObjectId) {
        objectAssertions.assertObjectId(expectedObjectId);
    }

    @Then("object name should be {string}")
    public void objectNameShouldBe(String expectedObjectName) {
        objectAssertions.assertObjectName(expectedObjectName);
    }

    @Then("object CPU model should be {string}")
    public void objectCpuModelShouldBe(String expectedCpuModel) {
        objectAssertions.assertCpuModel(expectedCpuModel);
    }

    @Then("only requested objects should be returned")
    public void onlyRequestedObjectsShouldBeReturned() {
        objectAssertions.assertOnlyRequestedIdsReturned();
    }

    @Then("response should support nullable data fields")
    public void responseShouldSupportNullableDataFields() {
        objectAssertions.assertNullableDataFieldExists();
    }

    @Then("response time should be within acceptable threshold")
    public void responseTimeShouldBeWithinThreshold() {
        responseAssertions.assertResponseTimeWithinThreshold();
    }

    @Then("consistent object details should be returned")
    public void consistentObjectDetailsShouldBeReturned() {
        objectAssertions.assertConsistentObjectNameAcrossCalls();
    }

    @Then("error message should be displayed")
    public void errorMessageShouldBeDisplayed() {
        responseAssertions.assertErrorMessagePresent();
    }

    @Then("object response should match expected schema")
    public void objectResponseShouldMatchExpectedSchema() {
        objectAssertions.assertObjectResponseSchema();
    }

    @Then("response body should match expected object {string} fields")
    public void responseBodyShouldMatchExpectedObjectFields(String objectKey) {
        if ("7".equals(objectKey)) {
            objectAssertions.assertResponseMatchesExpectedObject7();
        } else {
            objectAssertions.assertResponseMatchesExpectedResource("expected/object-" + objectKey + "-fields.json");
        }
    }
}
