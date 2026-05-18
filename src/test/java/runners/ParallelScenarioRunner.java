package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Optional runner for scenario-level parallel execution through TestNG DataProvider.
 * Keep this out of default CI because the public API can rate-limit quickly.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinitions", "actions", "assertions", "framework.parser"},
        plugin = {
                "pretty",
                "rerun:target/rerun/failed_scenarios.txt",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        }
)
public class ParallelScenarioRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
