package stepdefinitions;

import assertions.ObjectAssertions;
import assertions.ResponseAssertions;
import io.cucumber.java.en.Then;

public class CommonValidationSteps {

    private final ResponseAssertions responseAssertions;
    private final ObjectAssertions objectAssertions;

    public CommonValidationSteps(ResponseAssertions responseAssertions, ObjectAssertions objectAssertions) {
        this.responseAssertions = responseAssertions;
        this.objectAssertions = objectAssertions;
    }

    @Then("response status code should be {int}")
    public void responseStatusCodeShouldBe(int expectedStatusCode) {
        responseAssertions.assertStatusCode(expectedStatusCode);
    }

    @Then("json path {string} should equal {string}")
    public void jsonPathShouldEqual(String path, String expected) {
        objectAssertions.assertJsonPathEquals(path, expected);
    }

    @Then("json path {string} should not be null")
    public void jsonPathShouldNotBeNull(String path) {
        objectAssertions.assertJsonPathNotNull(path);
    }
}
