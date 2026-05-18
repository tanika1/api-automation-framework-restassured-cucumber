package stepdefinitions;

import actions.ObjectApiActions;
import framework.constants.ContextKeys;
import framework.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Hooks {

    private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);

    private final ObjectApiActions objectApiActions;

    public Hooks(ObjectApiActions objectApiActions) {
        this.objectApiActions = objectApiActions;
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        LOG.info("Starting scenario: {}", scenario.getName());
    }

    @After
    public void afterScenario(Scenario scenario) {
        try {
            Boolean cleanupRequired = ScenarioContext.get(ContextKeys.CLEANUP_REQUIRED, Boolean.class);
            if (Boolean.TRUE.equals(cleanupRequired)
                    && ScenarioContext.contains(ContextKeys.CREATED_OBJECT_ID)
                    && !scenario.getSourceTagNames().contains("@NoCleanup")) {
                objectApiActions.deleteCreatedObject();
            }
        } finally {
            ScenarioContext.clear();
            LOG.info("Finished scenario: {} | {}", scenario.getName(), scenario.getStatus());
        }
    }
}
