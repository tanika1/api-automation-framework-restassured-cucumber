package framework.client;

import framework.constants.ApiRoutes;
import framework.models.ObjectRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Arrays;

public class ObjectApiClient extends BaseApiClient {

    public Response createObject(ObjectRequest objectRequest) {
        return post(ApiRoutes.OBJECTS, objectRequest);
    }

    public Response updateObject(String objectId, ObjectRequest objectRequest) {
        return put(ApiRoutes.OBJECTS + "/" + objectId, objectRequest);
    }

    public Response getObjectById(String objectId) {
        return get(ApiRoutes.OBJECTS + "/" + objectId);
    }

    public Response getAllObjects() {
        return get(ApiRoutes.OBJECTS);
    }

    public Response getObjectsByIds(String... objectIds) {
        RequestSpecification querySpec = baseRequest();
        for (String objectId : objectIds) {
            querySpec = querySpec.queryParam("id", objectId.trim());
        }
        return querySpec.get(ApiRoutes.OBJECTS);
    }

    public Response deleteObject(String objectId) {
        return delete(ApiRoutes.OBJECTS + "/" + objectId);
    }

    public Response getObjectsByIdsFromCsv(String csvIds) {
        String[] ids = Arrays.stream(csvIds.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .toArray(String[]::new);
        return getObjectsByIds(ids);
    }
}
