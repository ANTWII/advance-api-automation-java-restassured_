package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.payment_method_module_helpers;
import helpers.UserManagement_Helpers.resources_module_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.json.JSONObject;

import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import utilities.WalletNetworkHelper;

import java.io.FileNotFoundException;

import java.util.*;

import static utilities.WalletNetworkHelper.getExpectedNetwork;

public class PaymentMethodTests extends BaseConfig {
    private final Faker faker = new Faker();


    /**
     * Test case to test Create payment methods
     */
    @TestRails(id = {"2480"})
    @Test(priority = 2, groups = {"regression", "smoke", "paymentmethod"}, dependsOnGroups = "kyc")
    public void test_create_user_payment_method(ITestContext context) throws FileNotFoundException {

        try {
            // Retrieve the list of existing payment methods
            Response listPaymentMethods = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId, context);
            JsonPath jsonPath = listPaymentMethods.getBody().jsonPath();

            // Extract existing payment methods count
            List<Map<String, Object>> paymentMethodsList = jsonPath.getList(".");
            int existingPaymentMethodsCount = paymentMethodsList.size();

            Response listPaymentMethodTypes = resources_module_helpers.GetPaymentMethodTypes(BearerToken, PincodeToken);

            // Extract "network" values from the "MOMO" array in the response
            List<String> telco = listPaymentMethodTypes.getBody().jsonPath().getList("MOMO.network", String.class);
            Assert.assertFalse(telco.isEmpty(), "No valid network values found!");
            logger.info("Extracted network values: {}", telco);

            // Ensure there are at most 5 payment methods
            while (existingPaymentMethodsCount < 5) {
                for (String network : telco) {
                    if (existingPaymentMethodsCount >= 5) break;

                    JSONObject requestBody = WalletNetworkHelper.createpaymentmethod(network, country);

                    Response response = payment_method_module_helpers.CreateUserPaymentMethod(
                            requestBody.toString(), BearerToken, PincodeToken, UserId, context);

                    try {

                        Assert.assertEquals(response.getStatusCode(), 201, "Expected HTTP status 201 for successful creation");
                        logger.info("*** Payment method successfully created and validated for network: {} ***", network);

                    } catch (AssertionError e) {
                        logger.error("{network}test_create_user_payment_method failed during payment method creation. Response: {}",network, response.getBody().asPrettyString());
                        throw e;
                    }

                    // Update the count of existing payment methods
                    listPaymentMethods = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId, context);
                    jsonPath = listPaymentMethods.getBody().jsonPath();
                    paymentMethodsList = jsonPath.getList(".");
                    existingPaymentMethodsCount = paymentMethodsList.size();
                }
            }
        } catch (Exception e) {
            logger.error("test_create_user_payment_method encountered an error: {}", e.getMessage(), e);
            throw e;
        }
    }


    /**
     * Test case to test Create payment methods when maximum payments have been exceeded
     */
    @TestRails(id = {"2497"})
    @Test(priority = 3, groups = {"regression","paymentmethod"}, dependsOnGroups = "kyc")
    public void test_create_payment_method_exceed_limit(ITestContext context) throws FileNotFoundException {

        // Retrieve the current list of payment methods
        Response listPaymentMethods = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId,context);
        JsonPath jsonPath = listPaymentMethods.getBody().jsonPath();

        // Extract the list of existing payment methods
        List<Map<String, Object>> paymentMethodsList = jsonPath.getList(".");
        int existingPaymentMethodsCount = paymentMethodsList.size();
        logger.info("Initial count of payment methods: {}", existingPaymentMethodsCount);

        // Fetch available payment method types
        Response listPaymentMethodTypes = resources_module_helpers.GetPaymentMethodTypes(BearerToken, PincodeToken);
        List<String> telco = listPaymentMethodTypes.getBody().jsonPath().getList("MOMO.network", String.class);
        Assert.assertFalse(telco.isEmpty(), "No valid network values found!");
        logger.info("Extracted network values: {}", telco);

        // Create payment methods until the count reaches 5
        for (int i = existingPaymentMethodsCount; i < 5; i++) {
            for (String network : telco) {
                if (existingPaymentMethodsCount >= 5) break;

                JSONObject requestBody = WalletNetworkHelper.createpaymentmethod(network, country);

                Response response = payment_method_module_helpers.CreateUserPaymentMethod(
                        requestBody.toString(), BearerToken, PincodeToken, UserId,context);



                Assert.assertEquals(response.getStatusCode(), 201, "Expected HTTP status 201 for successful creation");
                logger.info("*** Payment method successfully created and validated for network: {} ***", network);

                // Update the count of existing payment methods
                listPaymentMethods = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId,context);
                jsonPath = listPaymentMethods.getBody().jsonPath();
                paymentMethodsList = jsonPath.getList(".");
                existingPaymentMethodsCount = paymentMethodsList.size();
                logger.info("Updated count of payment methods: {}", existingPaymentMethodsCount);
            }
        }

        // Attempt to add a 6th payment method, which should fail
        JSONObject requestBody = WalletNetworkHelper.createpaymentmethod(telco.get(0), country);

        Response response = payment_method_module_helpers.CreateUserPaymentMethod(
                requestBody.toString(), BearerToken, PincodeToken, UserId,context);

        Assert.assertEquals(response.getStatusCode(), 400, "Expected HTTP status 400 when limit is exceeded");
        Assert.assertEquals(response.getBody().jsonPath().getString("details"), "User reached payment methods limit");
        logger.info("*** User reached payment methods limit successfully validated ***");
    }


    @TestRails(id={"2482"})
    @Test(priority = 1, groups = {"regression","paymentmethod"}, dependsOnGroups = "kyc")
    public void test_create_payment_method_with_invalid_network(ITestContext context) throws FileNotFoundException {
        // Attempt to create a payment method with an invalid network
       JSONObject requestBody = WalletNetworkHelper.createpaymentmethod("MTN", country);
        JSONObject dataObject = requestBody.getJSONObject("data");
        dataObject.put("network","fakenetwork");


        Response response = payment_method_module_helpers.CreateUserPaymentMethod(
                requestBody.toString(), BearerToken, PincodeToken, UserId, context);


        try {

            Assert.assertEquals(response.getStatusCode(), 500, "Expected HTTP status 500 for invalid network");
            logger.info("*** Invalid network test passed ***");
        } catch (AssertionError e) {
            logger.error("test_create_payment_method_with_invalid_network failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }

    @TestRails(id={"2492"})
    @Test(priority = 1, groups = {"regression","paymentmethod"}, dependsOnGroups = "kyc")
    public void test_create_payment_method_with_null_network(ITestContext context) throws FileNotFoundException {
        // Attempt to create a payment method with a null network
        JSONObject requestBody = WalletNetworkHelper.createpaymentmethod("MTN" ,country);
        JSONObject dataObject = requestBody.getJSONObject("data");
        dataObject.put("network",JSONObject.NULL);
        // Extract the "wallet_id" from the "data" object
        String mobilewalletId = dataObject.getString("wallet_id");
       String getExpectedNetwork =getExpectedNetwork(mobilewalletId,country);

        Response response = payment_method_module_helpers.CreateUserPaymentMethod(
                requestBody.toString(), BearerToken, PincodeToken, UserId, context);
        // Extract wallet_id and network from the response body
        String walletId = response.getBody().jsonPath().getString("data.wallet_id");
        String network = response.getBody().jsonPath().getString("data.network");

        try {

            Assert.assertEquals(response.getStatusCode(),201);
            Assert.assertEquals(network, getExpectedNetwork, "Expected network to match");
            logger.info("*** payment method successfully saved ****");
        } catch (AssertionError e) {
            logger.error("test_create_payment_method_with_null_network failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2493"})
    @Test(priority = 1, groups = {"regression","paymentmethod"}, dependsOnGroups = "kyc")
    public void test_create_payment_method_with_invalid_walletid(ITestContext context) throws FileNotFoundException {
        // Attempt to create a payment method with an invalid wallet_id
        JSONObject requestBody = WalletNetworkHelper.createpaymentmethod("MTN", country);
        requestBody.getJSONObject("data").put("wallet_id","0000"+faker.phoneNumber().phoneNumber()); // Invalid wallet_id

        Response response = payment_method_module_helpers.CreateUserPaymentMethod(
                requestBody.toString(), BearerToken, PincodeToken, UserId, context);

        // Validate the status code
        Assert.assertEquals(response.getStatusCode(), 400, "Expected HTTP status 400 for invalid wallet ID");

        // Validate the error code and message
        JsonPath jsonPath = response.getBody().jsonPath();
        String details = jsonPath.getString("details");
        String _message = jsonPath.getString("_message");

        int errorCode = jsonPath.getInt("error_code");

        Assert.assertEquals(errorCode, 1079, "Expected error code 1079 for invalid wallet ID");
        Assert.assertTrue(details.contains("Wallet ID format is not valid"),
                "Expected error message for invalid wallet ID format");
        Assert.assertTrue(_message.contains("wallet id must be either 10 or 12 digits long and start with the country code or 0"),
                "Expected detailed format validation message");

        logger.info("*** Invalid wallet ID test passed with proper validation ***");
    }



    /**
     *Test case to test Get  payment method By Id
     */
    @TestRails(id={"2585",})
    @Test(priority = 4,groups ={"regression","smoke","paymentmethod"}, dependsOnMethods = "test_create_user_payment_method")
    public void test_get_payment_method_byId(){


        Response response= payment_method_module_helpers.GetPaymentMethodById(BearerToken,PincodeToken,UserId,payment_method_id);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("*** payment method successfully retrieved ****");
        } catch (AssertionError e) {
            logger.error(" failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }



    }


    /**
     *Test case to test List payment methods
     */
    @TestRails(id={"2584",})
    @Test(priority = 4,groups ={"regression","smoke","paymentmethod"},dependsOnMethods = "test_create_user_payment_method")
    public void test_list_payment_methods(ITestContext context){


        Response response= payment_method_module_helpers.ListPaymentMethods(BearerToken,PincodeToken,UserId,context);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***payment method  List successfully retrieved and validated***");
        } catch (AssertionError e) {
            logger.error("test_list_payment_methods failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }


    /**
     * Test case to test removing all payment methods by ID.
     */
    @TestRails(id = {"2574"})
    @Test(priority = 6, groups = {"regression","smoke","paymentmethod"}, dependsOnMethods = "test_create_user_payment_method")
    public void test_remove_all_payment_methods(ITestContext context) {
        // Get the list of payment methods
        Response listPaymentMethods = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId,context);

        // Parse the response and filter IDs where "default" is false
        List<String> paymentMethodIDs = new ArrayList<>();
        JsonPath jsonPath = listPaymentMethods.getBody().jsonPath();
        List<Map<String, Object>> paymentMethods = jsonPath.getList("$");

        for (Map<String, Object> paymentMethod : paymentMethods) {
            Boolean isDefault = (Boolean) paymentMethod.get("default");
            if (isDefault != null && !isDefault) {
                paymentMethodIDs.add((String) paymentMethod.get("id"));
            }
        }

        // Ensure there are payment methods to remove
        Assert.assertFalse(paymentMethodIDs.isEmpty(), "No valid payment methods to remove!");

        // Remove each payment method and verify the response status code
        for (String paymentMethodID : paymentMethodIDs) {
            Response response = payment_method_module_helpers.RemovePaymentMethodById(BearerToken, PincodeToken, UserId, paymentMethodID);

            try {
                Assert.assertEquals(response.getStatusCode(), 200,
                        String.format("Failed to remove payment method with ID: %s", paymentMethodID));
                logger.info("*** Successfully removed payment method. ID: {} ***", paymentMethodID);
            } catch (AssertionError e) {
                logger.error("Failed to remove payment method. ID: {} Response: {}", paymentMethodID, response.getBody().asPrettyString());
                throw e;
            }
        }

        // Call ListPaymentMethods again to confirm all methods are removed
        Response listPaymentMethodsAfterRemoval = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId,context);
        List<Map<String, Object>> paymentMethodsAfterRemoval = listPaymentMethodsAfterRemoval.getBody().jsonPath().getList("$");

        // Verify no non-default payment methods remain
        for (Map<String, Object> paymentMethod : paymentMethodsAfterRemoval) {
            Boolean isDefault = (Boolean) paymentMethod.get("default");
            Assert.assertTrue(isDefault,
                    String.format("Found a non-default payment method after removal. ID: %s", paymentMethod.get("id")));
        }

        logger.info("*** All non-default payment methods successfully removed. ***");
    }

    /**
     * Test case to test removing all payment methods by ID.
     */
    @TestRails(id = {""})
    @Test(enabled = false, priority = 6, groups = {"regression","paymentmethod"}, dependsOnMethods = "test_remove_all_payment_methods")
    public void test_attempt_to_remove_default_payment_methods(ITestContext context) {
        // Get the list of payment methods
        Response listPaymentMethods = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId,context);

        // Parse the response and filter IDs where "default" is false
        List<String> paymentMethodIDs = new ArrayList<>();
        JsonPath jsonPath = listPaymentMethods.getBody().jsonPath();
        List<Map<String, Object>> paymentMethods = jsonPath.getList("$");

        for (Map<String, Object> paymentMethod : paymentMethods) {
            Boolean isDefault = (Boolean) paymentMethod.get("default");
            if (isDefault != null && isDefault) {
                paymentMethodIDs.add((String) paymentMethod.get("id"));
            }
        }

        // Ensure there are payment methods to remove
        Assert.assertFalse(paymentMethodIDs.isEmpty(), "No valid payment methods to remove!");

        // Remove each payment method and verify the response status code
        for (String paymentMethodID : paymentMethodIDs) {
            Response response = payment_method_module_helpers.RemovePaymentMethodById(BearerToken, PincodeToken, UserId, paymentMethodID);

            try {
                Assert.assertEquals(response.getStatusCode(), 200,
                        String.format("Failed to remove payment method with ID: %s", paymentMethodID));
                logger.info("*** Successfully removed payment method. ID: {} ***", paymentMethodID);
            } catch (AssertionError e) {
                logger.error("Failed to remove payment method. ID: {} Response: {}", paymentMethodID, response.getBody().asPrettyString());
                throw e;
            }
        }

        // Call ListPaymentMethods again to confirm all methods are removed
        Response listPaymentMethodsAfterRemoval = payment_method_module_helpers.ListPaymentMethods(BearerToken, PincodeToken, UserId,context);
        List<Map<String, Object>> paymentMethodsAfterRemoval = listPaymentMethodsAfterRemoval.getBody().jsonPath().getList("$");

        // Verify no non-default payment methods remain
        for (Map<String, Object> paymentMethod : paymentMethodsAfterRemoval) {
            Boolean isDefault = (Boolean) paymentMethod.get("default");
            Assert.assertTrue(isDefault,
                    String.format("Found a non-default payment method after removal. ID: %s", paymentMethod.get("id")));
        }

        logger.info("*** All non-default payment methods successfully removed. ***");
    }


}
