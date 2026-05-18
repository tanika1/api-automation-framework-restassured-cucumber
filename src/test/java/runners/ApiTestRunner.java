package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinitions", "actions", "assertions", "framework.parser"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/full-suite.html",
                "json:target/cucumber-reports/full-suite.json",
                "rerun:target/rerun/failed_scenarios.txt",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        }
)
public class ApiTestRunner extends AbstractTestNGCucumberTests {
}
