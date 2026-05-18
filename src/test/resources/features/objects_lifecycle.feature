@Lifecycle
Feature: Objects lifecycle API validation

  @Smoke @Positive
  Scenario: Create, retrieve and delete an object successfully
    When the user creates a new object with
      | namePrefix | Automation Device |
      | color      | Midnight          |
      | capacity   | 512 GB            |
    Then response status code should be 200
    And created object should have an id
    And created object should match request payload
    When the user retrieves the created object
    Then response status code should be 200
    And created object should match request payload
    When the user deletes the created object
    Then response status code should be 200
    And delete confirmation should reference created object id

  @Regression @Positive
  Scenario: Create object with explicit name and verify retrieval
    When the user creates an object with
      | name  | QA Automation Phone |
      | color | Silver              |
    Then response status code should be 200
    When the user retrieves the created object
    Then response status code should be 200
    And retrieved object name should be "QA Automation Phone"

  @Regression @Positive
  Scenario: Create, update, retrieve and delete an object successfully
    When the user creates a new object with
      | namePrefix | Automation Device |
      | color      | Midnight          |
      | capacity   | 512 GB            |
    Then response status code should be 200
    And created object should have an id
    When the user updates the created object with
      | name           | QA Automation Phone Updated |
      | year           | 2026                        |
      | price          | 1299.99                     |
      | CPU model      | Snapdragon X Elite          |
      | Hard disk size | 1 TB                        |
      | color          | Space Black                 |
    Then response status code should be 200
    And object should match latest request payload
    And json path "updatedAt" should not be null
    When the user retrieves the created object
    Then response status code should be 200
    And object should match latest request payload
    When the user deletes the created object
    Then response status code should be 200
    And delete confirmation should reference created object id

  @Negative @KnownIssue
  Scenario: Create object without name should be rejected
    When the user creates an object without a name with
      | color | Silver |
    Then response status code should be 400
    And error message should be displayed

  @Negative @KnownIssue
  Scenario: Create object with empty payload should be rejected
    When the user creates an object with an empty payload
    Then response status code should be 400
    And error message should be displayed

  @Negative
  Scenario: Update object that does not exist
    When the user updates object with id "999999" with
      | name  | Missing Object |
      | color | Black          |
    Then response status code should be 404
    And error message should be displayed

  @Negative
  Scenario: Delete object that does not exist
    When the user deletes object with id "999999"
    Then response status code should be 404
    And error message should be displayed

  @EdgeCase @NoCleanup
  Scenario: Retrieve deleted object returns not found
    When the user creates a new object with
      | namePrefix | Automation Device |
      | color      | Midnight          |
      | capacity   | 512 GB            |
    Then response status code should be 200
    When the user deletes the created object
    Then response status code should be 200
    When the user retrieves the created object
    Then response status code should be 404
    And error message should be displayed
