package utilities;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.TestListenerAdapter;

public class LogListener extends TestListenerAdapter {


    private static final Logger logger = LogManager.getLogger("FailedTestLogger");

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getName();
        Throwable error = result.getThrowable();

        // Retrieve the ITestContext to get the response attribute
        ITestContext context = result.getTestContext();
        Response response = (Response) context.getAttribute("response");

        // Get JSON response if available
        String jsonResponse = response != null ? response.getBody().asString() : "No response";

        logger.error("Test {} failed with error: {}", testName, error.getMessage());
        logger.error("Response JSON: {}", jsonResponse);
    }
}
