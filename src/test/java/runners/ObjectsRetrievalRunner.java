package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features/objects_retrieval.feature",
        glue = {"stepdefinitions", "actions", "assertions", "framework.parser"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/retrieval.html",
                "json:target/cucumber-reports/retrieval.json",
                "rerun:target/rerun/failed_scenarios.txt",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        }
)
public class ObjectsRetrievalRunner extends AbstractTestNGCucumberTests {

}
