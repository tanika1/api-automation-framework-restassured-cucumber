package framework.constants;

public final class ApiRoutes {

    private ApiRoutes() {
        throw new IllegalStateException(
                "ApiRoutes utility class should not be instantiated");
    }

    /*
     * Base Resource Paths
     */
    public static final String OBJECTS = "/objects";

    /*
     * Dynamic Resource Paths
     */
    public static final String OBJECT_BY_ID = "/objects/{objectId}";

    /*
     * Query Parameters
     */
    public static final String OBJECT_ID_PATH_PARAM = "objectId";
}