@Retrieval
Feature: Objects retrieval API validation

  @Smoke @Positive
  Scenario: Retrieve all available objects successfully
    When the user requests all objects
    Then response status code should be 200
    And objects response should not be empty
    And each object should contain mandatory fields

  @Regression @Positive
  Scenario: Retrieve single object successfully
    When the user retrieves object with id "7"
    Then response status code should be 200
    And json path "id" should equal "7"
    And json path "name" should equal "Apple MacBook Pro 16"
    And json path "data['CPU model']" should equal "Intel Core i9"

  @Regression @Positive
  Scenario: Compare retrieved object against expected JSON fields
    When the user retrieves object with id "7"
    Then response status code should be 200
    And response body should match expected object "7" fields

  @Regression @Positive
  Scenario: Retrieve multiple objects using query parameters
    When the user retrieves objects using ids "3,5,7"
    Then response status code should be 200
    And only requested objects should be returned

  @Negative
  Scenario: Retrieve object using invalid id
    When the user retrieves object with id "invalid-id"
    Then response status code should be 404
    And error message should be displayed

  @Negative
  Scenario: Retrieve object using non-existing numeric id
    When the user retrieves object with id "999999"
    Then response status code should be 404

  @Negative @KnownIssue
  Scenario: Retrieve object using empty id should be rejected
    When the user retrieves object with empty id
    Then response status code should be 400
    And error message should be displayed

  @EdgeCase
  Scenario: Validate objects containing null data section
    When the user requests all objects
    Then response should support nullable data fields

  @EdgeCase
  Scenario: Validate response time for object retrieval
    When the user retrieves object with id "7"
    Then response time should be within acceptable threshold

  @Contract
  Scenario: Validate object response schema consistency
    When the user retrieves object with id "7"
    Then object response should match expected schema

  @Regression
  Scenario: Validate repeated retrieval consistency
    When the user retrieves object with id "7" multiple times
    Then consistent object details should be returned
