package test.user_management_service;

import config.BaseConfig;
import helpers.UserManagement_Helpers.resources_module_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

public class ResourcesTest extends BaseConfig {

    /**
     *Test case to list payment method types
     */

    @BaseConfig.TestRails(id={"2528"})
    @Test(priority = 1,groups ={"regression","smoke","resources"},dependsOnGroups = "kyc")
    public void test_payment_method_types(ITestContext context){

        Response response= resources_module_helpers.GetPaymentMethodTypes(BearerToken,PincodeToken);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();


            // Optional: Validate the structure of the 'MOMO' field
            List<Map<String, String>> momoList = jsonPath.getList("MOMO");

            String country = (String) context.getSuite().getAttribute("country");
            if ("ug".equals(country)) {
                Assert.assertEquals(momoList.get(0).get("network"), "MTN");
                Assert.assertEquals(momoList.get(1).get("network"), "AIRTEL");
                Assert.assertEquals(momoList.size(), 2);
            } else if ("zm".equals(country)) {

                Assert.assertEquals(momoList.size(), 3);
                Assert.assertEquals(momoList.get(0).get("network"), "MTN");
                Assert.assertEquals(momoList.get(1).get("network"), "AIRTEL");
                Assert.assertEquals(momoList.get(2).get("network"), "ZAMTEL");

            } else {
                Assert.assertEquals(momoList.size(), 3);
                Assert.assertEquals(momoList.get(0).get("network"), "MTN");
                Assert.assertEquals(momoList.get(1).get("network"), "VODAFONE");
                Assert.assertEquals(momoList.get(2).get("network"), "ARTLTIGO");
            }
            logger.info("***payment method types successfully retrieved and validated *****");
        } catch (AssertionError e) {
            logger.error("test_payment_method_types failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    /**
     *Test case to display the database URL
     */

    @BaseConfig.TestRails(id={"2533"})
    @Test(priority = 2,groups ={"regression","smoke","resources"},dependsOnGroups = "kyc")
    public void test_get_database_url(ITestContext context){

        Response response= resources_module_helpers.get_GetDataBaseUrl(BearerToken);
        


        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***database URL successfully displayed*****");
        } catch (AssertionError e) {
            logger.error("test_get_database_url failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }

    /**
     *Test case to display the database URL
     */

    @BaseConfig.TestRails(id={"2534"})
    @Test(priority = 2,groups ={"regression","smoke","resources"},dependsOnGroups = "kyc")
    public void test_get_address_tree(ITestContext context){


        Response response= resources_module_helpers.get_GetAddressTree(BearerToken);
        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("*** all address successfully listed and validated *******");
        } catch (AssertionError e) {
            logger.error("test_get_address_tree failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }
}
