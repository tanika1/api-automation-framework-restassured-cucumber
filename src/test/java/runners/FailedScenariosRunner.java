package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Reruns scenarios listed by the Cucumber rerun plugin.
 * Run after a failed execution has produced target/rerun/failed_scenarios.txt.
 */
@CucumberOptions(
        features = "@target/rerun/failed_scenarios.txt",
        glue = {"stepdefinitions", "actions", "assertions", "framework.parser"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/rerun-failed.html",
                "json:target/cucumber-reports/rerun-failed.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        }
)
public class FailedScenariosRunner extends AbstractTestNGCucumberTests {
}
