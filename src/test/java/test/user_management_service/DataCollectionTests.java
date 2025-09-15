package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.data_collection_module_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import payload.DataCollection_Payload;

import java.util.Random;

public class DataCollectionTests extends BaseConfig {

    DataCollection_Payload DataCollection_Payload;

    private final Faker faker = new Faker();

    /**
     * Test case to Update data collection
     */
    @BaseConfig.TestRails(id = {"2518"})
    @Test(dependsOnMethods = "test_update_user_kyc_v2", priority = 1, groups = {"regression", "smoke", "datacollection"})
    public void test_update_data_collection(ITestContext context) throws InterruptedException {


        String session_id = faker.number().digits(13); //session id cannot exceed 16
        String device_platform;
        if ("zm".equalsIgnoreCase(country)) {
            device_platform = "android";
        } else {
            // Random selection between ios and android for other countries
            Random random = new Random();
            device_platform = random.nextBoolean() ? "ios" : "android";
        }


        DataCollection_Payload = new DataCollection_Payload();
        DataCollection_Payload.setDevice_id(deviceID);
        DataCollection_Payload.setSession_id(session_id);
        DataCollection_Payload.setDevice_platform(device_platform);

        Response response = data_collection_module_helpers.UpdateDataCollection(DataCollection_Payload, BearerToken, PincodeToken, UserId, context);


        JsonPath jsonPath = response.jsonPath();

        try {
            if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {
                // If session ID already exists, check for specific error details
                Assert.assertEquals(response.getStatusCode(), 400, "Expected HTTP status 400 for existing session ID");

                Assert.assertEquals(jsonPath.getString("details"), "Data collection session id already exists", "Expected 'Data collection session id already exists' detail");
                Assert.assertEquals(jsonPath.getInt("error_code"), 1095, "Expected error code 1095");
                logger.warn("** Data collection request failed due to existing session ID. **");
            } else {
                // For new session ID, expect a 200 OK status
                Assert.assertEquals(response.getStatusCode(), 200, "Expected HTTP status 200 for new session ID");
                logger.info("*** Data collection successfully verified and validated *******");
            }
        } catch (AssertionError e) {
            logger.error("test_update_data_collection failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
}