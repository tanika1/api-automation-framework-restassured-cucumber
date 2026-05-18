package actions;

import framework.client.ObjectApiClient;
import framework.constants.ContextKeys;
import framework.context.ScenarioContext;
import framework.models.ObjectRequest;
import framework.utils.TestDataFactory;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class ObjectApiActions {

    private static final Logger LOG = LoggerFactory.getLogger(ObjectApiActions.class);

    private final ObjectApiClient objectApiClient = new ObjectApiClient();

    public void fetchAllObjects() {
        storeResponse(objectApiClient.getAllObjects());
    }

    public void fetchObjectById(String objectId) {
        LOG.info("Fetching object id={}", objectId);
        storeResponse(objectApiClient.getObjectById(objectId));
    }

    public void fetchObjectsByIds(String csvIds) {
        String[] ids = csvIds.split(",");
        for (int i = 0; i < ids.length; i++) {
            ids[i] = ids[i].trim();
        }
        ScenarioContext.put(ContextKeys.REQUESTED_OBJECT_IDS, ids);
        storeResponse(objectApiClient.getObjectsByIdsFromCsv(csvIds));
    }

    public void fetchObjectTwice(String objectId) {
        Response first = objectApiClient.getObjectById(objectId);
        Response second = objectApiClient.getObjectById(objectId);
        ScenarioContext.put(ContextKeys.FIRST_RESPONSE, first);
        ScenarioContext.put(ContextKeys.SECOND_RESPONSE, second);
        ScenarioContext.put(ContextKeys.LAST_RESPONSE, second);
    }

    public void createObjectWithGeneratedName(String namePrefix, Map<String, Object> data) {
        createObject(TestDataFactory.objectWithGeneratedName(namePrefix, data));
    }

    public void createObjectWithName(String name, Map<String, Object> data) {
        createObject(TestDataFactory.objectWithData(name, data));
    }

    public void createObjectWithoutName(Map<String, Object> data) {
        createObject(TestDataFactory.objectWithoutName(data));
    }

    public void createEmptyObject() {
        createObject(TestDataFactory.emptyObject());
    }

    public void createObject(ObjectRequest request) {
        ScenarioContext.put(ContextKeys.LAST_REQUEST_PAYLOAD, request);
        Response response = objectApiClient.createObject(request);
        storeResponse(response);
        if (response.getStatusCode() == 200) {
            ScenarioContext.put(ContextKeys.CREATED_OBJECT_ID, response.jsonPath().getString("id"));
            ScenarioContext.put(ContextKeys.CLEANUP_REQUIRED, true);
            LOG.info("Created object id={}", response.jsonPath().getString("id"));
        }
    }

    public void deleteCreatedObject() {
        deleteObjectById(createdObjectId());
        Response response = ScenarioContext.get(ContextKeys.LAST_RESPONSE, Response.class);
        if (response != null && (response.getStatusCode() == 200 || response.getStatusCode() == 404)) {
            ScenarioContext.put(ContextKeys.CLEANUP_REQUIRED, false);
        }
    }

    public void deleteObjectById(String objectId) {
        LOG.info("Deleting object id={}", objectId);
        storeResponse(objectApiClient.deleteObject(objectId));
    }

    public void fetchCreatedObject() {
        fetchObjectById(createdObjectId());
    }

    public void updateCreatedObject(String updatedName, Map<String, Object> updatedData) {
        String objectId = createdObjectId();

        LOG.info("Updating object id={} with name={}", objectId, updatedName);

        ObjectRequest updatedRequest = TestDataFactory.objectWithData(updatedName, updatedData);

        ScenarioContext.put(ContextKeys.LAST_REQUEST_PAYLOAD, updatedRequest);

        Response response = objectApiClient.updateObject(objectId, updatedRequest);

        storeResponse(response);
    }

    public void updateObjectById(String objectId, String updatedName, Map<String, Object> updatedData) {
        LOG.info("Updating object id={} with name={}", objectId, updatedName);

        ObjectRequest updatedRequest = TestDataFactory.objectWithData(updatedName, updatedData);

        ScenarioContext.put(ContextKeys.LAST_REQUEST_PAYLOAD, updatedRequest);

        Response response = objectApiClient.updateObject(objectId, updatedRequest);

        storeResponse(response);
    }

    private void storeResponse(Response response) {
        ScenarioContext.put(ContextKeys.LAST_RESPONSE, response);
    }

    private String createdObjectId() {
        String objectId = ScenarioContext.get(ContextKeys.CREATED_OBJECT_ID, String.class);
        if (objectId == null || objectId.isBlank()) {
            throw new IllegalStateException("No created object id found in scenario context");
        }
        return objectId;
    }
}
