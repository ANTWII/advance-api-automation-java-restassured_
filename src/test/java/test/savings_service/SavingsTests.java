package test.savings_service;

import config.BaseConfig;
import helpers.Savings_Helpers.savings_module_helpers;
import helpers.UserManagement_Helpers.payment_method_module_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import payload.CreateSavings_Payload;
import utilities.WalletNetworkHelper;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Optional;


import static utilities.GenerateInvalidUserAttributes.invalidateBearerToken;
import static utilities.GenerateInvalidUserAttributes.invalidateUserAttribute;


/**
 * Test suite for Savings Service functionality.
 * Tests cover savings account creation, deposits, withdrawals, and various validation scenarios.
 */
public class SavingsTests extends BaseConfig {

    // Constants
    private static final String MTN_NETWORK = "MTN";
    private static final String VODAFONE_NETWORK = "VODAFONE";
    private static final String UNSUPPORTED_PAYMENT_METHOD_MESSAGE = "Unsupported payment method";
    private static final String GHANA_COUNTRY_CODE = "gh";
    private static final String ACTIVE_STATE = "ACTIVE";

    // ================= Data Providers =================
    @DataProvider(name = "invalidAmounts")
    public Object[][] getInvalidAmounts() {
        return new Object[][]{
                {getMinDepositAmount() - 0.1f, "Below minimum amount"},
                {getMaxDepositAmount() + 0.1f, "Above maximum amount"},
                {0.0f, "Zero amount"},
                {-getMinDepositAmount(), "Negative minimum amount"},
                {-getMaxDepositAmount(), "Negative maximum amount"}
        };
    }

    @DataProvider(name = "invalidDepositAmounts")
    public Object[][] getInvalidDepositAmounts() {
        return new Object[][]{
                {getMinDepositTransactionAmount() - 0.1f, "Below minimum deposit transaction amount"},
                {getMaxDepositTransactionAmount() + 0.1f, "Above maximum deposit transaction amount"},
                {0.0f, "Zero deposit amount"},
                {-getMinDepositTransactionAmount(), "Negative minimum deposit amount"},
                {-getMaxDepositTransactionAmount(), "Negative maximum deposit amount"}
        };
    }

    @DataProvider(name = "invalidWithdrawalAmounts")
    public Object[][] getInvalidWithdrawalAmounts() {
        return new Object[][]{
                {getMinWithdrawalTransactionAmount() - 0.1f, "Below minimum withdrawal amount"},
                {getDailyWithdrawalLimit() + 0.1f, "Above daily withdrawal limit"},
                {0.0f, "Zero withdrawal amount"},
                {-getMinWithdrawalTransactionAmount(), "Negative minimum withdrawal amount"},
                {-getDailyWithdrawalLimit(), "Negative maximum withdrawal amount"}
        };
    }


    // ================= Helper Methods =================


    private void skipIfNotGhana() {
        if (!GHANA_COUNTRY_CODE.equalsIgnoreCase(country)) {
            throw new SkipException("Skipping test - savings only available in Ghana");
        }
    }


    private CreateSavings_Payload createSavingsPayload(float amount, String paymentMethodId) {
        CreateSavings_Payload payload = new CreateSavings_Payload();
        payload.setAmount(amount);
        payload.setpayment_method_id(paymentMethodId);
        return payload;
    }


    private void assertExpectedError(Response response, int expectedStatusCode, String expectedMessage) {
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(response.getStatusCode(), expectedStatusCode, "Unexpected status code");


        if (expectedMessage != null) {
            softAssert.assertEquals(response.jsonPath().getString("details"), expectedMessage,
                    "Unexpected error message");
        }


        softAssert.assertAll();
    }


    // ================= Payment Method Helper Methods =================


    private String findOrCreateMtnPaymentMethod(ITestContext context) throws FileNotFoundException {
        return findOrCreatePaymentMethod(MTN_NETWORK, context);
    }


    private String findOrCreateUnsupportedPaymentMethod(ITestContext context) throws FileNotFoundException {
        // Find any non-MTN payment method
        Optional<String> existingMethod = findExistingPaymentMethod(
                context,
                network -> !MTN_NETWORK.equalsIgnoreCase(network)
        );


        return existingMethod.orElseGet(() -> createPaymentMethod(VODAFONE_NETWORK, context));
    }


    private String findOrCreatePaymentMethod(String targetNetwork, ITestContext context)
            throws FileNotFoundException {
        Optional<String> existingMethod = findExistingPaymentMethod(
                context,
                network -> targetNetwork.equalsIgnoreCase(network)
        );


        return existingMethod.orElseGet(() -> createPaymentMethod(targetNetwork, context));
    }


    private Optional<String> findExistingPaymentMethod(ITestContext context,
                                                       java.util.function.Predicate<String> networkPredicate) throws FileNotFoundException {
        Response listResponse = payment_method_module_helpers.ListPaymentMethods(
                BearerToken, PincodeToken, UserId, context
        );


        JsonPath jsonPath = listResponse.getBody().jsonPath();
        List<Map<String, Object>> paymentMethods = jsonPath.getList("$");


        return paymentMethods.stream()
                .filter(pm -> {
                    Map<String, Object> data = (Map<String, Object>) pm.get("data");
                    String network = (String) data.get("network");
                    return networkPredicate.test(network);
                })
                .map(pm -> (String) pm.get("id"))
                .findFirst();
    }


    private String createPaymentMethod(String network, ITestContext context) {
        try {
            JSONObject requestBody = WalletNetworkHelper.createpaymentmethod(network, country);
            Response response = payment_method_module_helpers.CreateUserPaymentMethod(
                    requestBody.toString(), BearerToken, PincodeToken, UserId, context
            );
            return response.getBody().jsonPath().getString("id");
        } catch (Exception e) {
            logger.error("Failed to create payment method for network: {}", network, e);
            throw new RuntimeException("Failed to create payment method", e);
        }
    }


    // ================= Amount Validation Helper Methods =================


    private float getMinDepositAmount() {
        return parseAmount(min_deposit_amount);
    }


    private float getMaxDepositAmount() {
        return parseAmount(max_deposit_amount);
    }


    private float getMinDepositTransactionAmount() {
        return parseAmount(min_deposit_transaction_amount);
    }


    private float getMaxDepositTransactionAmount() {
        return parseAmount(max_deposit_transaction_amount);
    }


    private float getMinWithdrawalTransactionAmount() {
        return parseAmount(min_withdrawal_transaction_amount);
    }


    private float getDailyWithdrawalLimit() {
        return parseAmount(daily_withdrawal_limit);
    }


    private float parseAmount(Object amount) {
        if (amount == null) {
            throw new IllegalStateException("Amount value is null");
        }
        try {
            return Float.parseFloat(amount.toString());
        } catch (NumberFormatException e) {
            logger.error("Failed to parse amount: {}", amount, e);
            throw new IllegalArgumentException("Invalid amount format: " + amount, e);
        }
    }


    // ================= Configuration Tests =================

    @TestRails(id={"2646"})
    @Test(priority = 1, groups = {"regression", "smoke", "savings"})
    public void test_get_savings_limits(ITestContext context) {
        skipIfNotGhana();

        Response response = savings_module_helpers.getSavings_Limits(
                BearerToken, PincodeToken, UserId, context
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("Successfully retrieved savings limits");
        } catch (AssertionError e) {
            logger.error("Test testGetSavingsLimits failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2619"})
    @Test(priority = 1, groups = {"regression", "smoke", "savings"})
    public void test_get_savings_config() {
        skipIfNotGhana();

        Response response = savings_module_helpers.getSavings_Config(
                BearerToken, PincodeToken, UserId
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("Successfully retrieved savings config");
        } catch (AssertionError e) {
            logger.error("Test testGetSavingsConfig failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    // ================= Account Management Tests =================

    @TestRails(id={"2620"})
    @Test(priority = 2, groups = {"regression", "smoke", "savings"})
    public void test_create_savings_account() {
        skipIfNotGhana();

        Response response = savings_module_helpers.createSavingsAccount(
                BearerToken, PincodeToken, UserId
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            Assert.assertEquals(response.jsonPath().getString("state"), ACTIVE_STATE);
            logger.info("Successfully created savings account");
        } catch (AssertionError e) {
            logger.error("Test testCreateSavingsAccount failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2621"})
    @Test(priority = 5, groups = {"regression", "smoke", "savings"})
    public void test_get_Savings_with_userId(ITestContext context) {
        skipIfNotGhana();

        Response response = savings_module_helpers.getSavings_user_ID(
                BearerToken, PincodeToken, UserId, context
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("Successfully retrieved savings using user ID");
        } catch (AssertionError e) {
            logger.error("Test testGetSavingsWithUserId failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    // ================= Savings Creation Tests =================
    @TestRails(id={"2663"})
    @Test(priority = 3, groups = {"regression", "smoke", "savings"})
    public void test_create_savings_account_with_invalid_bearerToken() {
        skipIfNotGhana();
        Response response = savings_module_helpers.createSavingsAccount(
                invalidateBearerToken(BearerToken), PincodeToken, UserId
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");
            logger.info("Savings-Savings Account Creation successfully failed invalid bearerToken ");
        } catch (AssertionError e) {
            logger.error("Test test_create_savings_account_with_invalid_bearerToken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2664"})
    @Test(priority = 3, groups = {"regression", "smoke", "savings"})
    public void test_create_savings_account_with_invalid_pincodeToken() {
        skipIfNotGhana();
        Response response = savings_module_helpers.createSavingsAccount(
                BearerToken, invalidateUserAttribute(PincodeToken), UserId
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");
            logger.info("Savings Account Creation with invalid pincode token failed as expected");
        } catch (AssertionError e) {
            logger.error("Test: test_create_savings_account_with_invalid_pincodeToken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2665"})
    @Test(priority = 3, groups = {"regression", "smoke", "savings"})
    public void test_create_savings_account_with_invalid_userID() {
        skipIfNotGhana();
        Response response = savings_module_helpers.createSavingsAccount(
                BearerToken, PincodeToken, invalidateUserAttribute(UserId)
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid auth credentials");
            logger.info("Savings Account Creation with invalid user_id failed as expected ");
        } catch (AssertionError e) {
            logger.error("Test: test_create_savings_account_with_invalid_userID failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2647"})
    @Test(priority = 3, groups = {"regression", "smoke", "savings"})
    public void test_create_savings_with_unsupported_network(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateUnsupportedPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMaxDepositAmount(), paymentMethodId
        );

        Response response = savings_module_helpers.CreateSavings(
                payload, BearerToken, PincodeToken, UserId
        );

        try {
            assertExpectedError(response, 400, UNSUPPORTED_PAYMENT_METHOD_MESSAGE);
            logger.info("Creating savings with unsupported network failed as expected");
        } catch (AssertionError e) {
            logger.error("Test: testCreateSavingsWithUnsupportedNetwork failed. Response: {}",
                    response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2648"})
    @Test(priority = 3, groups = {"regression", "smoke", "savings"},
            dataProvider = "invalidAmounts", dependsOnMethods = "test_create_savings_account")
    public void test_create_savings_with_invalid_amount(float amount, String description, ITestContext context)
            throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(amount, paymentMethodId);

        Response response = savings_module_helpers.CreateSavings(
                payload, BearerToken, PincodeToken, UserId
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid amount");
            logger.info("Creating savings with invalid amount ({}) failed as expected", description);
        } catch (AssertionError e) {
            logger.error("Test: testCreateSavingsWithInvalidAmount failed for {}. Response: {}",
                    description, response.getBody().asPrettyString());
            throw e;
        }
    }
    @TestRails(id={"2672"})
    @Test(priority = 4, groups = {"regression", "smoke", "savings"},testName = "Create Savings with exact minimum amount and a valid network but invalid bearer token")
    public void test_create_savings_minimum_amount_with_supported_network_but_invalid_bearerToken(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();


        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMinDepositAmount(), paymentMethodId
        );
        Response response = savings_module_helpers.CreateSavings(
                payload, invalidateBearerToken(BearerToken), PincodeToken, UserId
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");
            logger.info("Saving with minimum amount but invalid bearer token failed as expected ");
        } catch (AssertionError e) {
            logger.error("Test: test_create_savings_minimum_amount_with_supported_network_but_invalid_bearerToken failed . Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2673"})
    @Test(priority = 4, groups = {"regression", "smoke", "savings"},testName = "Create Savings with exact minimum amount and a valid network but invalid pincode token")
    public void test_create_savings_minimum_amount_with_supported_network_but_invalid_pincodeToken(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();


        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMinDepositAmount(), paymentMethodId
        );


        Response response = savings_module_helpers.CreateSavings(
                payload, BearerToken, invalidateUserAttribute(PincodeToken), UserId
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");
            logger.info("Savings with minimum amount but invalid pincode token failed as expected ");
        } catch (AssertionError e) {
            logger.error("Test: test_create_savings_minimum_amount_with_supported_network_but_invalid_bearerToken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2674"})
    @Test(priority = 4, groups = {"regression", "smoke", "savings"},testName = "Create Savings with exact minimum amount and a valid network but invalid user id")
    public void test_create_savings_minimum_amount_with_supported_network_but_invalid_userID(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();


        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMinDepositAmount(), paymentMethodId
        );


        Response response = savings_module_helpers.CreateSavings(
                payload, BearerToken, PincodeToken, invalidateUserAttribute(UserId)
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid auth credentials");
            logger.info("Saving test_create_savings_minimum_amount_with_supported_network_but_invalid_userID successfully failed due to invalid user_id ");
        } catch (AssertionError e) {
            logger.error("Test: test_create_savings_minimum_amount_with_supported_network_but_invalid_userID failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }




    @TestRails(id={"2649"})
    @Test(priority = 4, groups = {"regression", "smoke", "savings"},testName = "Create Savings with exact minimum amount and a valid network")
    public void test_create_savings_minimum_amount_and_with_supported_network(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMinDepositAmount(), paymentMethodId
        );

        Response response = savings_module_helpers.CreateSavings(
                payload, BearerToken, PincodeToken, UserId
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("Successfully created savings with supported MTN network");
        } catch (AssertionError e) {
            logger.error("Test test_create_savings_minimum_amount_and_with_supported_network failed. Response: {}",
                    response.getBody().asPrettyString());
            throw e;
        }
    }

    // ================= Deposit Tests =================

    @TestRails(id={"2650"})
    @Test(priority = 6, groups = {"regression", "smoke", "savings"},
            dataProvider = "invalidDepositAmounts", dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
    public void test_create_deposits_with_invalid_amount(float amount, String description, ITestContext context)
            throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(amount, paymentMethodId);

        Response response = savings_module_helpers.CreateDeposit(
                payload, BearerToken, PincodeToken, UserId, savingsid
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid amount");
            logger.info("Creating deposits with invalid amount ({}) failed as expected", description);
        } catch (AssertionError e) {
            logger.error("Test testCreateDepositsWithInvalidAmount failed for {}. Response: {}",
                    description, response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2651"})
    @Test(priority = 6, groups = {"regression", "smoke", "savings"},
            dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
    public void test_create_deposits_with_unsupported_network(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateUnsupportedPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMaxDepositAmount(), paymentMethodId
        );

        Response response = savings_module_helpers.CreateDeposit(
                payload, BearerToken, PincodeToken, UserId, savingsid
        );

        try {
            assertExpectedError(response, 400, UNSUPPORTED_PAYMENT_METHOD_MESSAGE);
            logger.info("Creating deposits with unsupported network failed as expected");
        } catch (AssertionError e) {
            logger.error("Test testCreateDepositsWithUnsupportedNetwork failed. Response: {}",
                    response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2666"})
    @Test(priority = 6, groups = {"regression", "smoke","savings"},dependsOnMethods="test_create_savings_minimum_amount_and_with_supported_network")
    public void test_create_deposits_with_invalid_bearerToken(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();


        skipIfNotGhana();


        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        String invalidBearerToken = invalidateBearerToken(BearerToken);
        CreateSavings_Payload payload = createSavingsPayload(getMinDepositAmount(), paymentMethodId);


        Response response = savings_module_helpers.CreateDeposit(
                payload,invalidateBearerToken(BearerToken), PincodeToken, UserId, savingsid
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");
            logger.info("Savings -test_create_deposits_with_invalid_bearerToken failed as expected ");
        } catch (AssertionError e) {
            logger.error("test_create_deposits_with_invalid_bearerToken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2667"})
    @Test(priority = 6, groups = {"regression", "smoke","savings"},dependsOnMethods="test_create_savings_minimum_amount_and_with_supported_network")
    public void test_create_deposits_with_invalid_pincodeToken(ITestContext context)
            throws FileNotFoundException {
        skipIfNotGhana();


        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(getMinDepositAmount(), paymentMethodId);


        Response response = savings_module_helpers.CreateDeposit(
                payload, BearerToken, invalidateUserAttribute(PincodeToken), UserId, savingsid
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");;
            //logger.info("Creating deposits with invalid amount ({}) failed as expected", description);
            logger.info("Savings -test_create_deposits_with_invalid_pincodeToken failed as expected");
        } catch (AssertionError e) {
            logger.error("test_create_deposits_with_invalid_pincodetoken is suppose to fail due to invalid pincode. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2668"})
    @Test(priority = 6, groups = {"regression", "smoke","savings"},dependsOnMethods="test_create_savings_minimum_amount_and_with_supported_network")
    public void test_create_deposits_with_invalid_userID(  ITestContext context)
            throws FileNotFoundException {
        skipIfNotGhana();


        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(getMinDepositAmount(), paymentMethodId);


        Response response = savings_module_helpers.CreateDeposit(
                payload, BearerToken, PincodeToken, invalidateUserAttribute(UserId), savingsid
        );


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid auth credentials");
            logger.info("Saving test_create_deposits_with_invalid_userId failed as expected ");
        } catch (AssertionError e) {
            logger.error("Test test_create_deposits_with_invalid_userId  failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2652"})
    @Test(priority = 7, groups = {"regression", "smoke", "savings"},
            dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
    public void test_create_deposits_with_supported_network(ITestContext context) throws FileNotFoundException, InterruptedException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMinDepositAmount(), paymentMethodId
        );

        Response response = savings_module_helpers.CreateDeposit(
                payload, BearerToken, PincodeToken, UserId, savingsid
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("Successfully created deposits with supported MTN network");
            
            // Poll for deposit completion - inline polling logic
            int maxAttempts = 60; // Maximum wait time: 60 seconds
            int pollInterval = 1; // Start with 1 second
            int elapsedTime = 0;
            boolean depositFirstCompleted = false;
            boolean depositCompleted = false;
            
            logger.info("*** Polling for deposit completion... ***");
            
            while (elapsedTime < maxAttempts && (!depositFirstCompleted || !depositCompleted)) {
                Response getSavingsResponse = savings_module_helpers.getSavings_user_ID(
                    BearerToken, PincodeToken, UserId, context
                );
                
                if (getSavingsResponse.getStatusCode() == 200) {
                    // Check latest transactions for completion status
                    var latestTransactions = getSavingsResponse.jsonPath().getList("saving_accounts[0].latest_transactions");
                    
                    if (latestTransactions != null && !latestTransactions.isEmpty()) {
                        for (Object transaction : latestTransactions) {
                            Map<String, Object> txn = (Map<String, Object>) transaction;
                            String type = (String) txn.get("type");
                            String status = (String) txn.get("status");
                            
                            if ("DEPOSIT_FIRST".equals(type) && "COMPLETED".equals(status)) {
                                depositFirstCompleted = true;
                                logger.info("*** DEPOSIT_FIRST transaction completed ***");
                            }
                            
                            if ("DEPOSIT".equals(type) && "COMPLETED".equals(status)) {
                                depositCompleted = true;
                                logger.info("*** DEPOSIT transaction completed ***");
                            }
                        }
                    }
                    
                    // If both transactions are completed, break the loop
                    if (depositFirstCompleted && depositCompleted) {
                        logger.info("*** All deposit transactions completed successfully within {} seconds ***", elapsedTime);
                        break;
                    }
                }
                
                // Wait before next poll with exponential backoff (capped at 5 seconds)
                Thread.sleep(pollInterval * 1000);
                elapsedTime += pollInterval;
                pollInterval = Math.min(pollInterval * 2, 5);
            }
            
            // Assert that both transactions completed within the timeout
            Assert.assertTrue(depositFirstCompleted && depositCompleted, 
                String.format("🔴 Deposit transactions not completed within %d seconds. " +
                    "DEPOSIT_FIRST: %s, DEPOSIT: %s", 
                    maxAttempts, depositFirstCompleted ? "COMPLETED" : "PENDING", 
                    depositCompleted ? "COMPLETED" : "PENDING"));
            
        } catch (AssertionError e) {
            logger.error("Test testCreateDepositsWithSupportedNetwork failed. Response: {}",
                    response.getBody().asPrettyString());
            throw e;
        }
    }



    @TestRails(id={"2653"})
    @Test(priority = 8, groups = {"regression", "savings"})
    public void test_deposit_with_precise_amounts(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);

        // Test various precise amounts based on GHS having 2 decimal places
        float[] preciseAmounts = {100.01f, 250.50f, 999.99f, 1234.56f};

        for (float amount : preciseAmounts) {
            CreateSavings_Payload payload = createSavingsPayload(amount, paymentMethodId);
            Response response = savings_module_helpers.CreateDeposit(
                    payload, BearerToken, PincodeToken, UserId, savingsid
            );

            try {
                Assert.assertEquals(response.getStatusCode(), 200);
                logger.info("Deposit with precise amount {} GHS succeeded", amount);
            } catch (AssertionError e) {
                logger.error("Test testDepositWithPreciseAmounts failed for amount: {}. Response: {}",
                        amount, response.getBody().asPrettyString());
                throw e;
            }
        }
    }


    @TestRails(id={"2654"})
    @Test(priority = 8, groups = {"regression", "savings"},dependsOnMethods="test_create_deposits_with_supported_network")
    public void test_multiple_deposits_within_daily_limit(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);

        // Make multiple deposits that together approach daily limit (5000)
        float[] depositAmounts = {getMinDepositTransactionAmount(),getMinDepositAmount(), getMaxDepositTransactionAmount()};
        float totalDeposited = getMinDepositAmount();
        float maxDepositedLimit = getMaxDepositTransactionAmount();


        for (float amount : depositAmounts) {
            CreateSavings_Payload payload = createSavingsPayload(amount, paymentMethodId);
            Response response = savings_module_helpers.CreateDeposit(
                    payload, BearerToken, PincodeToken, UserId, savingsid
            );

            try {
                if (totalDeposited + amount <=maxDepositedLimit) {
                    Assert.assertEquals(response.getStatusCode(), 200);
                    totalDeposited += amount;
                    logger.info("Deposit of {} GHS succeeded. Total today: {}", amount, totalDeposited);
                } else {
                    Assert.assertEquals(response.getStatusCode(), 400);
                    logger.info("Deposit of {} GHS rejected - would exceed daily limit", amount);
                }
            } catch (AssertionError e) {
                logger.error("Test testMultipleDepositsWithinDailyLimit failed for amount: {}. Response: {}",
                        amount, response.getBody().asPrettyString());
                throw e;
            }
        }
    }

    @TestRails(id={"2655"})
    @Test(priority = 9, groups = {"regression", "smoke", "savings"},
            dataProvider = "invalidWithdrawalAmounts", dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
    public void test_withdraw_with_invalid_amount(float amount, String description, ITestContext context)
            throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(amount, paymentMethodId);

        Response response = savings_module_helpers.WithdrawSavings(
                payload, BearerToken, PincodeToken, UserId, savingsid
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertEquals(response.jsonPath().getString("details"), "Invalid amount");
            logger.info("Withdrawing savings with invalid amount ({}) failed as expected", description);
        } catch (AssertionError e) {
            logger.error("Test testWithdrawSavingsWithInvalidAmount failed. Response: {}",
                    description, response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2656"})
    @Test(priority = 9, groups = {"regression", "smoke", "savings"},
            dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
    public void test_withdraw_with_unsupported_network(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateUnsupportedPaymentMethod(context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMaxDepositAmount(), paymentMethodId
        );

        Response response = savings_module_helpers.WithdrawSavings(
                payload, BearerToken, PincodeToken, UserId, savingsid
        );

        try {
            assertExpectedError(response, 400, UNSUPPORTED_PAYMENT_METHOD_MESSAGE);
            logger.info("Withdrawing savings with unsupported network failed as expected");
        } catch (AssertionError e) {
            logger.error("Test testWithdrawSavingsWithUnsupportedNetwork failed. Response: {}",
                    response.getBody().asPrettyString());
            throw e;
        }
    }


   @TestRails(id={"2669"})
   @Test(priority = 9, groups = {"regression", "smoke", "savings"},
           dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
   public void test_withdraw_with_invalid_bearerToken(ITestContext context) throws FileNotFoundException {
       skipIfNotGhana();


       String paymentMethodId = findOrCreateMtnPaymentMethod(context);


       CreateSavings_Payload payload = createSavingsPayload(
               getMinDepositAmount(), paymentMethodId
       );


       Response response = savings_module_helpers.WithdrawSavings(
               payload, invalidateBearerToken(BearerToken), PincodeToken, UserId, savingsid
       );


       try {
           Assert.assertEquals(response.getStatusCode(), 401);
           Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");
           logger.info("Savings -Withdrawal failed as expected ");
       } catch (AssertionError e) {
           logger.error("test_create_deposits_with_invalid_bearerToken failed. Response: {}", response.getBody().asPrettyString());
           throw e;
       }
   }


   @TestRails(id={"2670"})
   @Test(priority = 9, groups = {"regression", "smoke", "savings"}, dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
   public void test_withdraw_with_invalid_pincodeToken(ITestContext context) throws FileNotFoundException {
       skipIfNotGhana();


       String paymentMethodId = findOrCreateMtnPaymentMethod(context);
       CreateSavings_Payload payload = createSavingsPayload(
               getMinDepositAmount(), paymentMethodId
       );


       Response response = savings_module_helpers.WithdrawSavings(
               payload, BearerToken, invalidateUserAttribute(PincodeToken), UserId, savingsid
       );


       try {
           Assert.assertEquals(response.getStatusCode(), 401);
           Assert.assertEquals(response.jsonPath().getString("details"), "Invalid token");
           logger.info("Savings test_withdraw_with_invalid_pincodeToken failed as expected ");
       } catch (AssertionError e) {
           logger.error("test_create_deposits_with_invalid_pincodetoken failed. Response: {}", response.getBody().asPrettyString());
           throw e;
       }
   }


   @TestRails(id={"2671"})
   @Test(priority = 9, groups = {"regression", "smoke", "savings"},
           dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
   public void test_withdraw_with_invalid_userID(ITestContext context) throws FileNotFoundException {
       skipIfNotGhana();


       String paymentMethodId = findOrCreateMtnPaymentMethod(context);
       CreateSavings_Payload payload = createSavingsPayload(
               getMinDepositAmount(), paymentMethodId
       );


       Response response = savings_module_helpers.WithdrawSavings(
               payload, BearerToken, PincodeToken, invalidateUserAttribute(UserId), savingsid
       );


       try {
           Assert.assertEquals(response.getStatusCode(), 401);
           Assert.assertEquals(response.jsonPath().getString("details"), "Invalid auth credentials");
           logger.info("Savings withdrawal with invalid user_id failed as expected");
       } catch (AssertionError e) {
           logger.error("Test withdrawal with invalid user_id failed. Response: {}", response.getBody().asPrettyString());
           throw e;
       }
   }


    @TestRails(id={"2657"})
    @Test(priority = 9, groups = {"regression", "smoke", "savings"},
            dependsOnMethods = "test_create_savings_minimum_amount_and_with_supported_network")
    public void test_withdraw_With_supported_network(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);
        savings_module_helpers.getSavings_user_ID(
                BearerToken, PincodeToken, UserId, context);
        CreateSavings_Payload payload = createSavingsPayload(
                getMinDepositAmount(), paymentMethodId
        );

        Response response = savings_module_helpers.WithdrawSavings(
                payload, BearerToken, PincodeToken, UserId, savingsid
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("Successfully withdrew savings with supported MTN network");
        } catch (AssertionError e) {
            logger.error("Test testWithdrawSavingsWithSupportedNetwork failed. Response: {}",
                    response.getBody().asPrettyString());
            throw e;
        }
    }



    @TestRails(id={"2658"})
    @Test(priority = 10, groups = {"regression", "savings"},dependsOnMethods="test_create_deposits_with_supported_network")
    public void test_multiple_withdrawals_within_daily_limit(ITestContext context) throws FileNotFoundException {
        skipIfNotGhana();

        String paymentMethodId = findOrCreateMtnPaymentMethod(context);

        // Make multiple withdrawals that together approach daily withdrawal limit
        float[] withdrawalAmounts = {getMinWithdrawalTransactionAmount(),getMinDepositAmount(),getDailyWithdrawalLimit()};
        float totalwithdrwals = getMinWithdrawalTransactionAmount();
        float maxwithdrwalLimit = getDailyWithdrawalLimit();


        for (float amount : withdrawalAmounts) {
            CreateSavings_Payload payload = createSavingsPayload(amount, paymentMethodId);
            Response response = savings_module_helpers.WithdrawSavings(
                    payload, BearerToken, PincodeToken, UserId, savingsid
            );


            try {
                if (totalwithdrwals + amount <=maxwithdrwalLimit) {
                    Assert.assertEquals(response.getStatusCode(), 200);
                    totalwithdrwals += amount;
                    logger.info("withdrwals of {} GHS succeeded. Total today: {}", amount, totalwithdrwals);
                } else {
                    Assert.assertEquals(response.getStatusCode(), 400);
                    logger.info("withdrwals of {} GHS rejected - would exceed daily limit", amount);
                }
            } catch (AssertionError e) {
                logger.error("Test test_multiple_withdrawals_within_daily_limit failed for amount: {}. Response: {}",
                        amount, response.getBody().asPrettyString());
                throw e;
            }
        }
    }
}
