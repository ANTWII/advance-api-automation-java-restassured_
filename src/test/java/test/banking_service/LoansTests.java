package test.banking_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.BankingServices_Helpers.loans_module_helpers;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.MatcherAssert.assertThat;
import org.testng.asserts.SoftAssert;
import payload.*;
import utilities.LoanReason;

import java.io.FileNotFoundException;

import java.math.BigDecimal;
import java.util.*;


public class LoansTests extends BaseConfig {

    private final Faker faker = new Faker();

    LoanInstallmentSchedule_Payload LoanInstallmentSchedule;
    CreateLoan_Payload CreateLoan;
    Repay_loan_Payload RepayLoan;
    DeviceInfo_Payload DeviceInfo;
    DisburseLoan_Payload DisburseLoan;

    /**
     *Test case get Loan Limits  using the user ID
     */

    //Data Driven tests  getting loans Limits
    @DataProvider(name="loan_limit")
    public Object[][] get_limit() {

        return new Object[][]{
                {Map.of("limit","false")} ,
                {Map.of("limit","true")} ,


        };

    }




    @DataProvider(name = "loanAmountProvider")
    public Object[][] loanAmountProvider(ITestContext context) {
        // Retrieve global suite attributes
        float minLoanAmount = Float.parseFloat(min_loan_amount.toString());
        float maxLoanAmount =  Float.parseFloat(max_loan_amount.toString());


        return new Object[][]{
                {Map.of("amount", minLoanAmount )},
                {Map.of("amount", maxLoanAmount)},
        };
    }


    //Data Driven tests  creating loan schedule with invalid min and invalid maximum loan amounts


    @DataProvider(name = "loan_amounts")
    public Object[][] invalid_loan_amounts(ITestContext context) {
        // Retrieve global suite attributes
        float minLoanAmount = Float.parseFloat(min_loan_amount.toString());
        float maxLoanAmount =  Float.parseFloat(max_loan_amount.toString());


        return new Object[][]{
                {Map.of("amount", minLoanAmount - 1)}, // Below min loan amount
                {Map.of("amount", maxLoanAmount + 1)}, // Above max loan amount
                {Map.of("amount", 0.0f)} ,          // Zero amount
                {Map.of("amount",-(minLoanAmount))},             // negative minimum amount
                {Map.of("amount",-(maxLoanAmount))}              // negative maximum amount

        };
    }

    /**
     *Test case to test test_create_loan_max_loan_amount
     */
    // DataProvider method
    @DataProvider(name = "forbiddenRepayDatesProvider")
    public Object[][] forbiddenRepayDatesProvider() {
        // Convert the List to a 2D Object array (TestNG data provider format)
        Object[][] data = new Object[forbiddenRepayDates.size()][1];

        for (int i = 0; i < forbiddenRepayDates.size(); i++) {
            data[i][0] = forbiddenRepayDates.get(i); // Fill the array with each date string
        }

        return data;
    }

    /**
     *Test case get Loan using the Loan ID
     */
    //Data Driven tests  getting loans, Details Levels
    @DataProvider(name="detaillevel")
    public Object[][] AddDetailLevel() {

        return new Object[][]{
                {Map.of("details_level","BASIC")} ,
                {Map.of("details_level","FULL")} ,


        };

    }
    /**
     *assert for minimum loan amount in ghana temporarily commented out
     */


    @TestRails(id = {"2681"})
    @Test(priority = 1, groups = {"regression", "smoke","loans"}, dataProvider = "loan_limit")
    public void test_get_loan_limits_without_authentication(Map<String, String> data, ITestContext context) {
        String loanLimits = data.get("limit");
        // Attempt to get loan limits without authentication
        Response response = loans_module_helpers.GetLoanLimits(
                "", PincodeToken, UserId, deviceID, context, loanLimits
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("errorMessage"), "Name mismatch" );
            sa.assertEquals(jsonPath.getString("error_code"), "2007" );

            logger.info("***  getting loan limits without auth failed successfully *******");
        } catch (AssertionError e) {
            logger.error("Test test_get_loan_limits_without_authentication failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id = {"2685"})
    @Test(enabled = false, priority = 1, groups = {"regression", "smoke","loans"}, dataProvider = "loan_limit")
    public void test_get_loan_limits_without_pincodeToken(Map<String, String> data, ITestContext context) {
        String loanLimits = data.get("limit");
        Response response = loans_module_helpers.GetLoanLimits(
                BearerToken, "", UserId, deviceID, context, loanLimits
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("errorMessage"), "Name mismatch" );
            sa.assertEquals(jsonPath.getString("error_code"), "2007" );

            logger.info("***  getting loan limits without pincodeToken failed successfully *******");
        } catch (AssertionError e) {
            logger.error("Test test_get_loan_limits_without_pincodeToken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }



    @TestRails(id = {"2423", "2424", "2425", "2426", "2427", "2428", "2429", "2430", "2431", "2432",
             "2434", "2435", "2436", "2437", "2438", "2439", "2440", "2441", "2442", "2443","2608"})
    @Test(priority = 2, groups = {"regression", "smoke","loans"}, dataProvider = "loan_limit")
    public void test_get_loan_Limits(Map<String, String> data, ITestContext context) {
        String loanLimits = data.get("limit");
        Response response = loans_module_helpers.GetLoanLimits(
                BearerToken, PincodeToken, UserId, deviceID, context, loanLimits
        );

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa = new SoftAssert();

            float minLoanAmount = jsonPath.getFloat("min_loan_amount");
            float maxLoanAmount = jsonPath.getFloat("max_loan_amount");
            float defaultLoanAmount = jsonPath.getFloat("default_loan_amount");

            // Common validations for all countries
            sa.assertTrue(maxLoanAmount > minLoanAmount, "Maximum loan amount must be greater than minimum loan amount.");
            sa.assertTrue(defaultLoanAmount >= minLoanAmount && defaultLoanAmount <= maxLoanAmount,
                    "Default loan amount must be between min and max loan amounts.");

            // Country-specific validations
            if (country.equalsIgnoreCase("gh")) {
                sa.assertTrue(minLoanAmount >= 50.0f, "Minimum loan amount for Ghana must be at least 50.");
                sa.assertEquals(jsonPath.getString("currency.currency_code"), "GHS");
                sa.assertEquals(jsonPath.getString("currency.symbol"), "₵");
                sa.assertEquals(jsonPath.getInt("currency.numeric_code"), 936);

                String expectedPattern = LoanLevelToTest.equals("wrib_BIZ")
                        ? "UCBLL_A_\\d{2}_V\\d{1}"
                        : "UCLL_A_\\d{2}_v\\d{1}";

              //  sa.assertTrue(jsonPath.getString("product_name").matches(expectedPattern),
                    //    "Product name format is invalid (expected format: " + expectedPattern + ").");

            } else if (country.equalsIgnoreCase("ug")) {
                sa.assertTrue(minLoanAmount >= 12500.0f, "Minimum loan amount for Uganda must be at least 12500.");
                sa.assertEquals(jsonPath.getString("currency.currency_code"), "UGX");
                sa.assertEquals(jsonPath.getString("currency.symbol"), "USh");
                sa.assertEquals(jsonPath.getInt("currency.numeric_code"), 800);

                String expectedPattern = LoanLevelToTest.equals("wrib_BIZ")
                        ? "UCBLL_A_\\d{2}_V\\d{1}"
                        : "UG_UCLL_A_\\d{2}_v\\d{1}";

           //     sa.assertTrue(jsonPath.getString("product_name").matches(expectedPattern),
                     //   "Product name format is invalid (expected format: " + expectedPattern + ").");
               // sa.assertEquals(jsonPath.getInt("default_fraction_digits"), 0);

            }
            else if (country.equalsIgnoreCase("zm")) {
                sa.assertTrue(minLoanAmount >= 50.0f, "Minimum loan amount for Zambia must be at least 50.");
                sa.assertEquals(jsonPath.getString("currency.currency_code"), "ZMW");
                sa.assertEquals(jsonPath.getString("currency.symbol"), "K");
                sa.assertEquals(jsonPath.getInt("currency.numeric_code"), 967);
                sa.assertEquals(jsonPath.getInt("currency.default_fraction_digits"), 2);

                String expectedPattern = LoanLevelToTest.equals("wrib_BIZ")
                        ? "UCBLL_A_\\d{2}_V\\d{1}"
                        : "UCLL_A_\\d{2}_v\\d{1}";

                // sa.assertTrue(jsonPath.getString("product_name").matches(expectedPattern),
                //        "Product name format is invalid (expected format: " + expectedPattern + ").");
            }
            // Additional validations common to all countries
            sa.assertTrue(jsonPath.getFloat("interest_rate") > 0, "Interest rate must be positive.");
            sa.assertTrue(jsonPath.getFloat("administration_fee") > 0, "Administration fee must be positive.");
            sa.assertTrue(jsonPath.getFloat("penalty_fee") > 0, "Penalty fee must be positive.");
            sa.assertTrue(jsonPath.getFloat("penalty_rate") > 0, "Penalty rate must be positive.");
            sa.assertTrue(jsonPath.getInt("installments_count") >= 1, "Installments count must be at least 1.");

           // sa.assertEquals(jsonPath.getString("product_type"), "PERSONAL");
            String expectedProductType = LoanLevelToTest.equals("wrib_BIZ")
                    ? "wrib_BIZ"
                    : "PERSONAL";

            sa.assertEquals(jsonPath.getString("product_type"), expectedProductType,
                    "Incorrect product type (expected: " + expectedProductType + ").");

            sa.assertNull(jsonPath.getString("client_type"), "Client type must be null.");
       //     sa.assertTrue(jsonPath.getInt("default_repay_days") <= 30, "default_repay_days  must be at least 30 days.");
            sa.assertTrue(jsonPath.getInt("max_repay_days") >= 30, "max_repay_days  must be at least 30 days.");
            sa.assertEquals(jsonPath.getInt("min_repay_days"), 10);
// New validations for forbidden_repay_dates
            List<String> forbiddenRepayDates = jsonPath.getList("forbidden_repay_dates");
            sa.assertNotNull(forbiddenRepayDates, "Forbidden repay dates should not be null.");
            sa.assertFalse(forbiddenRepayDates.isEmpty(), "Forbidden repay dates should not be empty.");

            // Ensure all forbidden dates are formatted as 'yyyy-MM-dd'
            for (String date : forbiddenRepayDates) {
                sa.assertTrue(date.matches("\\d{4}-\\d{2}-\\d{2}"),
                        "Forbidden repay date " + date + " does not match the expected format 'yyyy-MM-dd'.");
            }

            // Finalize soft assertions
            sa.assertAll();

            // Schema validation
       response.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("getLoan_LimitSchema.json"));
            logger.info("Loan limits successfully retrieved and validated.");
        } catch (AssertionError e) {
            logger.error("Test test_get_loan_Limits failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    /**
     *Test case get Loan Config  using the user ID
     */
    @TestRails(id={"2498"})
    @Test(priority = 3,groups ={"regression","smoke","loans"}/* dependsOnMethods = "testCreateUserPaymentMethod"*/)
    public void test_get_loan_config(ITestContext context){


        Response response= loans_module_helpers.GetLoanConfig(BearerToken,PincodeToken,UserId);
        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***Loan Configs successfully retrieved and validated  *******");
        } catch (AssertionError e) {
            logger.error("test_get_loan_config failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }




    }

    /**
     *Test case to test_Loan_Schedule_with_maximum_loan_amount
     */
    @TestRails(id={"2511"})
    @Test(priority = 6,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_get_loan_Limits")
    public void test_Loan_Schedule_with_maximum_loan_amount(ITestContext context){
        LoanInstallmentSchedule=new LoanInstallmentSchedule_Payload();
        LoanInstallmentSchedule.setLoan_amount(max_loan_amount);
        LoanInstallmentSchedule.setProduct_name(product_name);
        LoanInstallmentSchedule.setInstallments_count((Integer) installments_count);
        LoanInstallmentSchedule.setFirst_repayment_period((Integer) default_repay_days);

        Response response= loans_module_helpers.InstallmentsSchedule(LoanInstallmentSchedule,BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***Loans schedule  successfully created and verified****");
        } catch (AssertionError e) {
            logger.error("test_Loan_Schedule_with_maximum_loan_amount failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
    /**
     *Test case to test_Loan_Schedule_with_minimum_loan_amount
     */
    @TestRails(id={"2537"})
    @Test(priority = 6,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_get_loan_Limits")
    public void test_Loan_Schedule_with_minimum_loan_amount(ITestContext context){

        LoanInstallmentSchedule=new LoanInstallmentSchedule_Payload();
        LoanInstallmentSchedule.setLoan_amount(min_loan_amount);
        LoanInstallmentSchedule.setProduct_name(product_name);
        LoanInstallmentSchedule.setInstallments_count((Integer) installments_count);
        LoanInstallmentSchedule.setFirst_repayment_period((Integer) default_repay_days);

        Response response= loans_module_helpers.InstallmentsSchedule(LoanInstallmentSchedule,BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***Loans schedule with maximum loan amount successfully created and verified *******");
        } catch (AssertionError e) {
            logger.error("test_Loan_Schedule_with_minimum_loan_amount failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }



    /**
     *Test case to test_Loan_Schedule_with_minimum_loan_amount
     * implement boundry value analysis and test the values with invalid minimum and maximum amounts
     */



    @TestRails(id={"2538"})
    @Test(priority = 5,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_get_loan_Limits",dataProvider = "loan_amounts")
    public void test_Loan_Schedule_with_invalid_default_loan_amount(Map<String, Float> data,ITestContext context){

        float  loan_amount=data.get("amount");
        LoanInstallmentSchedule=new LoanInstallmentSchedule_Payload();
        LoanInstallmentSchedule.setLoan_amount(loan_amount);
        LoanInstallmentSchedule.setProduct_name(product_name);
        LoanInstallmentSchedule.setInstallments_count((Integer) installments_count);
        LoanInstallmentSchedule.setFirst_repayment_period((Integer) default_repay_days);

        Response response= loans_module_helpers.InstallmentsSchedule(LoanInstallmentSchedule,BearerToken,PincodeToken,UserId);

        Assert.assertEquals(response.getStatusCode(),200);
        try {

            Assert.assertEquals(response.getStatusCode(),200);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            // Test Amount: Ensure the amount matches the expected value.
            sa.assertEquals(jsonPath.getString("total_to_pay"), (null) );

            logger.info("*** Loans schedule created with a invalid loan amount of "+ loan_amount + " returned a null total_to_repay *******");

        } catch (AssertionError e) {
            logger.error("test_Loan_Schedule_with_invalid_loan_amount failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    @TestRails(id={"2570"})
    @Test( dependsOnMethods ="test_get_loan_Limits" ,priority = 3,groups ={"regression","smoke","loans"},dataProvider = "forbiddenRepayDatesProvider")
    public void test_create_loan_using_forbidden_dates(String forbiddenRepayDate,ITestContext context) throws FileNotFoundException {
        System.out.println("Testing loan creation with forbidden date: " + forbiddenRepayDate);
        // Get a random reason for loan using enum
        LoanReason loanReason = faker.options().option(LoanReason.values());
        String reason = loanReason.getTextKey();
        logger.info("Testing loan creation with forbidden dates with reason: {} ({})", loanReason.getDisplayText(), reason);

        // Get a random reason for loan
        DeviceInfo=new DeviceInfo_Payload();
        DeviceInfo.setDevice_id(deviceID);
        DeviceInfo.setPlatform(platform);
        DeviceInfo.setClient_version("1.1.1.48");
        DeviceInfo.setAndroid_id("Version 17.2 (Build 21C62)");
        DeviceInfo.setClient_ip("null");
        DeviceInfo.setDevice_model("iPhone");
        DeviceInfo.setPlatform_version("1.1.1.55");
        // DeviceInfo.setAppsflyer_id(appsflyer);
        DeviceInfo.setKochava_id(kochava_id);

        CreateLoan=new CreateLoan_Payload();
        CreateLoan.setReason(reason);
        CreateLoan.setFirst_repayment_date(forbiddenRepayDate);
        CreateLoan.setInstallments_count((Integer) installments_count);
        CreateLoan.setAmount(max_loan_amount);
        CreateLoan.setSession_id(session_id);
        CreateLoan.setDevice_info(DeviceInfo);

        Response response= loans_module_helpers.CreateLoan_V1(CreateLoan,BearerToken,PincodeToken,UserId,context);


        try {

            Assert.assertEquals(response.getStatusCode(),400);


            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();

            assertThat(jsonPath.getString("details"), equalToIgnoringCase("Invalid first repayment date"));

            Assert.assertEquals(jsonPath.getString("error_code"), "2063");



            logger.info("***Loan with forbidden dates not  created *******");
        } catch (AssertionError e) {
            logger.error("test_create_loan_using_forbidden_dates failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }




    @TestRails(id={"2459","2460","2461","2462","2463","2464","2465","2466","2536","2458"})
    @Test(dependsOnMethods = "test_get_loan_Limits", priority = 4, groups = {"regression", "smoke","loans"}, dataProvider = "loanAmountProvider")
    public void test_create_loan(Map<String, Float> data, ITestContext context) throws FileNotFoundException, InterruptedException {

        float loanAmount = data.get("amount");
        String loanState=null;
        String status=null;
        // Get a random reason for loan using enum
        LoanReason loanReason = faker.options().option(LoanReason.values());
        String reason = loanReason.getTextKey();
        logger.info("Testing loan creation with reason: {} ({})", loanReason.getDisplayText(), reason);

        DeviceInfo = new DeviceInfo_Payload();
        DeviceInfo.setDevice_id(deviceID);
        DeviceInfo.setPlatform(platform);
        DeviceInfo.setClient_version("1.1.1.48");
        DeviceInfo.setAndroid_id("Version 17.2 (Build 21C62)");
        DeviceInfo.setClient_ip("null");
        DeviceInfo.setDevice_model("iPhone");
        DeviceInfo.setPlatform_version("1.1.1.55");
        DeviceInfo.setKochava_id(kochava_id);

        CreateLoan_Payload CreateLoan = new CreateLoan_Payload();
        CreateLoan.setReason(reason);
        CreateLoan.setFirst_repayment_date(first_repayment_date);
        CreateLoan.setInstallments_count((Integer) installments_count);
        CreateLoan.setAmount((Float) loanAmount);
        CreateLoan.setSession_id(session_id);
        CreateLoan.setDevice_info(DeviceInfo);

        Response response = loans_module_helpers.CreateLoan_V1(CreateLoan, BearerToken, PincodeToken, UserId, context);

        JsonPath jsonPath = response.jsonPath();
        String loan_id = jsonPath.getString("id");

        Assert.assertEquals(response.getStatusCode(), 202);

        int maxWaitTime = 100;
        int pollInterval = 1;
        int elapsedTime = 0;

        Response getLoanDetails = null;
        boolean conditionsMet = false;

        while (elapsedTime < maxWaitTime) {
            getLoanDetails = loans_module_helpers.GetLoanByLoanID("FULL", loan_id, BearerToken, PincodeToken, UserId);

            if (getLoanDetails.getStatusCode() == 200) {
                JsonPath loanDetailsJsonPath = getLoanDetails.jsonPath();
                 loanState = loanDetailsJsonPath.getString("loan_state");
                 status = loanDetailsJsonPath.getString("status");
                if ("PENDING_APPROVAL".equals(loanState) && "PENDING".equals(status)) {
                    conditionsMet = true;
                    break;
                }
            }
            Thread.sleep(pollInterval * 1000);
            elapsedTime += pollInterval;
            pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
        }

        Assert.assertTrue(conditionsMet, "Loan did not transition to PENDING_APPROVAL and PENDING status within the allowed time.");

        try {
            response.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("createLoanV1_Schema.json"));

            SoftAssert sa = new SoftAssert();
            sa.assertEquals(jsonPath.getFloat("amount"), loanAmount);
        //    sa.assertEquals(jsonPath.getString("loan_state"), loanState);
            sa.assertFalse(jsonPath.getBoolean("active"));
           // sa.assertTrue(jsonPath.getString("last_modified").matches("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}$"));
          //  sa.assertEquals(jsonPath.getFloat("total_paid"), 0.0f, 0.0);
           // sa.assertNull(jsonPath.getString("disbursement_date"));
       //     sa.assertEquals(jsonPath.getString("status"), status);

            sa.assertAll();

            logger.info("*** Loan successfully created with {} and validated successfully ***", loanAmount);
        } catch (AssertionError e) {
            logger.error("test_create_loan failed for {}. Response: {}", loanAmount, response.getBody().asPrettyString());
            throw e;
        }
    }

    /**
     * Test case to test_create_loan_with_invalid_loan_amount
     */
    @TestRails(id={"2529"})
    @Test(dependsOnMethods = "test_get_loan_Limits", priority = 3, groups = {"regression", "smoke", "loans"}, dataProvider = "loan_amounts")
    public void test_create_loan_with_invalid_loan_amount(Map<String, Float> data, ITestContext context) {

        // Get a random reason for loan using enum
        LoanReason loanReason = faker.options().option(LoanReason.values());
        String reason = loanReason.getTextKey();
        logger.info("Testing invalid loan amount loan creation with reason: {} ({})", loanReason.getDisplayText(), reason);

        // Generating a invalid min and max amounts
        float randomAmount = data.get("amount");

        DeviceInfo = new DeviceInfo_Payload();
        DeviceInfo.setDevice_id(deviceID);
        DeviceInfo.setPlatform(platform);
        DeviceInfo.setClient_version("1.1.1.48");
        DeviceInfo.setAndroid_id("Version 17.2 (Build 21C62)");
        DeviceInfo.setClient_ip("null");
        DeviceInfo.setDevice_model("iPhone");
        DeviceInfo.setPlatform_version("1.1.1.55");
        DeviceInfo.setKochava_id(kochava_id);

        CreateLoan = new CreateLoan_Payload();
        CreateLoan.setReason(reason);
        CreateLoan.setFirst_repayment_date(first_repayment_date);
        CreateLoan.setInstallments_count((Integer) (installments_count));
        CreateLoan.setAmount(randomAmount);
        CreateLoan.setSession_id(session_id);
        CreateLoan.setDevice_info(DeviceInfo);

        Response response = loans_module_helpers.CreateLoan_V1(CreateLoan, BearerToken, PincodeToken, UserId, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa = new SoftAssert();
            sa.assertEquals(jsonPath.getString("details"), "Invalid loan amount");
            sa.assertEquals(jsonPath.getString("error_code"), "2065");

            sa.assertAll();

            logger.info("***Loan creation with invalid loan amount not successful *******");
        } catch (AssertionError e) {
            logger.error("test_create_loan_with_invalid_loan_amount failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    /**
     * Test case to test_create_loan_without authentication
     */
    @TestRails(id={"2679"})
    @Test(dependsOnMethods = "test_get_loan_Limits", priority = 3, groups = {"regression", "smoke", "loans"})
    public void test_create_loan_without_authentication( ITestContext context) {

        // Get a random reason for loan using enum
        LoanReason loanReason = faker.options().option(LoanReason.values());
        String reason = loanReason.getTextKey();
        logger.info("Testing loan creation withoutout authentication: {} ({})", loanReason.getDisplayText(), reason);

        DeviceInfo = new DeviceInfo_Payload();
        DeviceInfo.setDevice_id(deviceID);
        DeviceInfo.setPlatform(platform);
        DeviceInfo.setClient_version("1.1.1.48");
        DeviceInfo.setAndroid_id("Version 17.2 (Build 21C62)");
        DeviceInfo.setClient_ip("null");
        DeviceInfo.setDevice_model("iPhone");
        DeviceInfo.setPlatform_version("1.1.1.55");
        DeviceInfo.setKochava_id(kochava_id);

        CreateLoan = new CreateLoan_Payload();
        CreateLoan.setReason(reason);
        CreateLoan.setFirst_repayment_date(first_repayment_date);
        CreateLoan.setInstallments_count((Integer) (installments_count));
        CreateLoan.setAmount(min_loan_amount);
        CreateLoan.setSession_id(session_id);
        CreateLoan.setDevice_info(DeviceInfo);

        Response response = loans_module_helpers.CreateLoan_V1(CreateLoan, "", PincodeToken, UserId, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa = new SoftAssert();
            sa.assertEquals(jsonPath.getString("details"), "Invalid token");
            sa.assertEquals(jsonPath.getString("error_code"), "1009");

            sa.assertAll();

            logger.info("***Loan creation without authentication failed successful *******");
        } catch (AssertionError e) {
            logger.error("test_create_loan_without_authentication failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    /**
     * Test case to test_create_loan_without authentication
     */
    @TestRails(id={"2680"})
    @Test(enabled = false, dependsOnMethods = "test_get_loan_Limits", priority = 3, groups = {"regression", "smoke", "loans"})
    public void test_create_loan_without_pincodeToken( ITestContext context) {

        // Get a random reason for loan using enum
        LoanReason loanReason = faker.options().option(LoanReason.values());
        String reason = loanReason.getTextKey();
        logger.info("Testing invalid loan creation without pincodetoken: {} ({})", loanReason.getDisplayText(), reason);



        DeviceInfo = new DeviceInfo_Payload();
        DeviceInfo.setDevice_id(deviceID);
        DeviceInfo.setPlatform(platform);
        DeviceInfo.setClient_version("1.1.1.48");
        DeviceInfo.setAndroid_id("Version 17.2 (Build 21C62)");
        DeviceInfo.setClient_ip("null");
        DeviceInfo.setDevice_model("iPhone");
        DeviceInfo.setPlatform_version("1.1.1.55");
        DeviceInfo.setKochava_id(kochava_id);

        CreateLoan = new CreateLoan_Payload();
        CreateLoan.setReason(reason);
        CreateLoan.setFirst_repayment_date(first_repayment_date);
        CreateLoan.setInstallments_count((Integer) (installments_count));
        CreateLoan.setAmount(min_loan_amount);
        CreateLoan.setSession_id(session_id);
        CreateLoan.setDevice_info(DeviceInfo);

        Response response = loans_module_helpers.CreateLoan_V1(CreateLoan, BearerToken, "", UserId, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa = new SoftAssert();
            sa.assertEquals(jsonPath.getString("details"), "Invalid token");
            sa.assertEquals(jsonPath.getString("error_code"), "1009");

            sa.assertAll();

            logger.info("***Loan creation without pincode token failed successful *******");
        } catch (AssertionError e) {
            logger.error("test_create_loan_without_pincodeToken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2499"})
    @Test(priority = 7,groups ={"regression","smoke","loans"},dataProvider = "detaillevel", dependsOnMethods = "test_create_loan")
    public void test_get_loan_level(Map<String, String> data,ITestContext context){


        String details=data.get("details_level");

        Response response= loans_module_helpers.GetLoanByLoanID(details,loanid,BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***" + details.toUpperCase() + "- Get loan using loan ID successfully retrieved and validated **");

        } catch (AssertionError e) {
            logger.error("test_get_loan_level failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }



    @TestRails(id={"2503"})
    @Test(enabled = false,priority = 7,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_create_loan")
    public void test_get_loan_agreement(ITestContext context){

        Response response= loans_module_helpers.GetLoanAgreement(loanid,BearerToken,PincodeToken,UserId);
        

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***  loan Agreement successfully retrieved and validated***");
        } catch (AssertionError e) {
            logger.error("test_get_loan_agreement failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    @TestRails(id={"2500"})
    @Test(priority = 7,groups ={"regression","smoke","loans"},dataProvider = "detaillevel")
    public void test_get_loans_userID(Map<String, String> data,ITestContext context){

        String details=data.get("details_level");
        Response response= loans_module_helpers.GetLoans(details,BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***get loan using user ID successfully retrieved and validated****");
        } catch (AssertionError e) {
            logger.error("test_get_loans_userID failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
    /**
     *Test case to withdraw from the loan application process
     */
    @BaseConfig.TestRails(id={"2539","2510"})
    @Test(priority = 8,groups ={"regression","smoke","loans"},dependsOnMethods = "test_create_loan")
    public void test_withdraw_loan(ITestContext context) throws FileNotFoundException {
        Map<String, String> data=Map.of("limit","true");


        Response response= loans_module_helpers.WithdrawLoan(loanid,BearerToken,PincodeToken,UserId);

        Response getloandetails= loans_module_helpers.GetLoanByLoanID("FULL",loanid,BearerToken,PincodeToken,UserId);

        // Parse JSON response
        JsonPath jsonPath = getloandetails.jsonPath();


        try {
            Assert.assertEquals(jsonPath.getString("loan_state"), "CLOSED");
            Assert.assertEquals(jsonPath.getString("status"), "CLOSED_WITHDRAWN");


            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***loan successfully withdrawn**");
        } catch (AssertionError e) {
            logger.error("test_withdraw_loan failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    /**
     * Test case to create a new loan after withdrawals.
     * This test will call the following:
     * - testGetLoanLimits_UserID
     * - test_create_loan_max_loan_amount
     * - test_Loan_Schedule_with_maximum_loan_amount
     */
    @TestRails(id = {"2540"})
    @Test(groups = {"regression", "smoke","loans"}, dependsOnMethods = "test_withdraw_loan")
    public void test_createloans_after_withdrawal(ITestContext context) throws FileNotFoundException, InterruptedException {

        // Define maximum loan amount
        float maxLoanAmount = Float.parseFloat(max_loan_amount.toString());

        // Call dependent tests
        Map<String, String> limit = Map.of("limit", "true");
        test_get_loan_Limits(limit, context);

        Map<String, Float> loan = Map.of("amount", maxLoanAmount);
        test_create_loan(loan, context);

        // Poll for the loan state and status
        int maxWaitTime = 100; // Maximum wait time in seconds
        int pollInterval = 1; // Polling interval in seconds
        int elapsedTime = 0;
        boolean conditionsMet = false;
        Response getLoanDetailsResponse = null;

        while (elapsedTime < maxWaitTime) {
            getLoanDetailsResponse = loans_module_helpers.GetLoans("FULL", BearerToken, PincodeToken, UserId);

            if (getLoanDetailsResponse.getStatusCode() == 200) {
                JsonPath loanDetailsJsonPath = getLoanDetailsResponse.jsonPath();
                String loanState = loanDetailsJsonPath.getString("[0].loan_state");
                String status = loanDetailsJsonPath.getString("[0].status");

                if ("PENDING_APPROVAL".equals(loanState) && "PENDING".equals(status))  {
                    conditionsMet = true;
                    break;
                }
            }
            Thread.sleep(pollInterval * 1000);
            elapsedTime += pollInterval;
            pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
        }

        try {
            // Assert the loan state and status
            Assert.assertTrue(conditionsMet, "Loan did not transition to Loan-state:PENDING_APPROVAL and Loan-Status: PENDING");

            logger.info("*** Restarting loan process after loans withdrawal works fine ***");
        } catch (AssertionError e) {
            logger.error("test_createloans_after_withdrawal failed. Response: {}",getLoanDetailsResponse.getBody().asPrettyString());
            throw e;
        }
    }





    @TestRails(id={"2547"})
    @Test(priority = 9,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_get_loan_level")
    public void test_disburseLoan_with_valid_payment_id_of_another_user(ITestContext context){
        String anotherUserPaymentID="6876860ce251fcbe61cdb97d";
        DisburseLoan=new DisburseLoan_Payload();
        DisburseLoan.setPayment_method_id(anotherUserPaymentID);
        Response response= loans_module_helpers.DisburseLoan_LoanID(DisburseLoan,loanid,BearerToken,PincodeToken,UserId);
        

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("errorMessage"), "Name mismatch" );
            sa.assertEquals(jsonPath.getString("errorCode"), "3020" );
            sa.assertAll();
            logger.info("***  disburse loan using a valid payment id of  another user test passed *******");
        } catch (AssertionError e) {
            logger.error("Test test_disburseLoan_with_valid_payment_id_of_another_user failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    @TestRails(id={"2546"})
    @Test(priority = 9,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_get_loan_level")
    public void test_disburseLoan_with_invalid_payment_id(ITestContext context){
        String Payment_method_id = payment_method_id.substring(0, payment_method_id.length() - 1) + "Z";
        DisburseLoan=new DisburseLoan_Payload();
        DisburseLoan.setPayment_method_id(Payment_method_id);
        Response response= loans_module_helpers.DisburseLoan_LoanID(DisburseLoan,loanid,BearerToken,PincodeToken,UserId);
        

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("errorMessage"), "Name mismatch" );
            sa.assertEquals(jsonPath.getString("error_code"), "2007" );

            logger.info("***  disburse loan using invalid payment id-Test passed*******");
        } catch (AssertionError e) {
            logger.error("Test test_disburseLoan_with_invalid_payment_id failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    @TestRails(id={"2676"})
    @Test(priority = 9,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_get_loan_level")
    public void test_disburse_loan_without_authentication(ITestContext context){
        DisburseLoan=new DisburseLoan_Payload();
        DisburseLoan.setPayment_method_id(payment_method_id);
        Response response= loans_module_helpers.DisburseLoan_LoanID(DisburseLoan,loanid,"",PincodeToken,UserId);


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("errorMessage"), "Name mismatch" );
            sa.assertEquals(jsonPath.getString("error_code"), "2007" );

            logger.info("***  disburse loan using invalid payment id-Test passed*******");
        } catch (AssertionError e) {
            logger.error("Test test_disburseLoan_with_invalid_payment_id failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    @TestRails(id={"2677"})
    @Test(enabled = false, priority = 9,groups ={"regression","smoke","loans"}, dependsOnMethods = "test_get_loan_level")
    public void test_disburse_loan_without_pincodeToken(ITestContext context){
        DisburseLoan=new DisburseLoan_Payload();
        DisburseLoan.setPayment_method_id(payment_method_id);
        Response response= loans_module_helpers.DisburseLoan_LoanID(DisburseLoan,loanid,BearerToken,"",UserId);


        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("errorMessage"), "Name mismatch" );
            sa.assertEquals(jsonPath.getString("error_code"), "2007" );

            logger.info("***  disburse loan using invalid payment id-Test passed*******");
        } catch (AssertionError e) {
            logger.error("Test test_disburseLoan_with_invalid_payment_id failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    @TestRails(id = {"2506"})
    @Test(priority = 10, groups = {"regression", "smoke","loans"}, dependsOnMethods = "test_get_loan_level")
    public void test_disburseLoan_with_valid_payment_id_on_current_user(ITestContext context) throws InterruptedException {

        // Initialize the disburse loan payload
        DisburseLoan = new DisburseLoan_Payload();
        DisburseLoan.setPayment_method_id(payment_method_id);

        // Call the disburse loan API
        Response response = loans_module_helpers.DisburseLoan_LoanID(DisburseLoan, loanid, BearerToken, PincodeToken, UserId);
        Assert.assertEquals(response.getStatusCode(), 202, "Disburse loan request failed. Expected status code 202.");

        // Poll for loan state and status
        int maxWaitTime = 100; // Maximum wait time in seconds
        int pollInterval = 1; // Polling interval in seconds
        int elapsedTime = 0;
        boolean conditionsMet = false;
        Response getLoanDetailsResponse = null;

        while (elapsedTime < maxWaitTime) {
            getLoanDetailsResponse = loans_module_helpers.GetLoanByLoanID("FULL", loanid, BearerToken, PincodeToken, UserId);

            if (getLoanDetailsResponse.getStatusCode() == 200) {
                JsonPath loanDetailsJsonPath = getLoanDetailsResponse.jsonPath();
                String loanState = loanDetailsJsonPath.getString("loan_state");
                String status = loanDetailsJsonPath.getString("status");

                if ("ACTIVE".equals(loanState) && "OPEN".equals(status)) {
                    conditionsMet = true;
                    break;
                }
            }

            Thread.sleep(pollInterval * 1000);
            elapsedTime += pollInterval;
            pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
        }

        try {
            // Assert final loan state and status
            Assert.assertTrue(conditionsMet, "Loan did not transition to ACTIVE and OPEN within the allowed time.");

            // Parse JSON response for additional validations
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa = new SoftAssert();

            boolean expectedDisasterInsured = LoanLevelToTest.equals("wrib_BIZ") && country.equalsIgnoreCase("gh");
            sa.assertEquals(jsonPath.getBoolean("disaster_insured"), expectedDisasterInsured,
                    "Disaster insurance status mismatch (expected: " + expectedDisasterInsured + ").");


            sa.assertAll(); // Mandatory for soft assertions

            logger.info("*** Disburse loan using a valid payment ID on the current user was successful ***");
        } catch (AssertionError e) {
            logger.error("Test test_disburseLoan_with_valid_payment_id_on_current_user failed. Response: {}",
                    getLoanDetailsResponse != null ? getLoanDetailsResponse.getBody().asPrettyString() : "No response available");
            throw e;
        }
    }

    @TestRails(id={"2542"})
    @Test(priority = 11,groups ={"regression","loans"}, dependsOnMethods = "test_disburseLoan_with_valid_payment_id_on_current_user")
    public void test_repay_loan_with_invalid_payment_method_id(ITestContext context){
        String invalidPaymentID=payment_method_id+faker.hashCode();
        RepayLoan=new Repay_loan_Payload();
        RepayLoan.setAmount((repay_amount));
        RepayLoan.setpayment_method_id(invalidPaymentID);
        Response response= loans_module_helpers.Repay_Loan(RepayLoan,loanid,BearerToken,PincodeToken,UserId);
        

        try {
            Assert.assertEquals(response.getStatusCode(),400);
// Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("details"), "Payment method not found" );
            sa.assertEquals(jsonPath.getString("errorMessage"), "Payment method not found" );

            sa.assertEquals(jsonPath.getString("error_code"), "1031" );
            sa.assertAll();
            logger.info("***Disbursing loan with invalid payment ID- test passed*******");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_with_invalid_payment_method_id failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id = {"2587"})
    @Test(priority = 12, groups = {"regression","loans"}, dependsOnMethods = "test_disburseLoan_with_valid_payment_id_on_current_user")
    public void test_repay_loan_with_zero_amount(ITestContext context) throws InterruptedException {
        try {
            // Initialize the repay loan payload with zero amount
            RepayLoan = new Repay_loan_Payload();
            RepayLoan.setAmount(BigDecimal.valueOf(0.0f));
            RepayLoan.setpayment_method_id(payment_method_id);

            // Call the repay loan API
            Response response = loans_module_helpers.Repay_Loan(RepayLoan, loanid, BearerToken, PincodeToken, UserId);
            Assert.assertEquals(response.getStatusCode(), 400, "Repay loan request with zero amount should fail.");
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("details"), "Invalid loan amount" );
            sa.assertEquals(jsonPath.getString("error_code"), "2065" );
            sa.assertAll();
            logger.info("Repay loan using zero amount test passed.");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_with_zero_amount failed.", e);
            throw e;
        }
    }



    @TestRails(id = {"2588"})
    @Test(priority = 12, groups = {"regression","loans"}, dependsOnMethods = "test_disburseLoan_with_valid_payment_id_on_current_user")
    public void test_repay_loan_without_authentication(ITestContext context) throws InterruptedException {
        try {
            // Initialize the repay loan payload
            RepayLoan = new Repay_loan_Payload();
            RepayLoan.setAmount(BigDecimal.valueOf(min_loan_amount));
            RepayLoan.setpayment_method_id(payment_method_id);

            // Call the repay loan API without authentication tokens
            Response response = loans_module_helpers.Repay_Loan(RepayLoan, loanid, "", "", UserId);
            Assert.assertEquals(response.getStatusCode(), 401, "Repay loan request without authentication should fail.");
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("error_code"), "1009" );
            sa.assertEquals(jsonPath.getString("details"), "Invalid token" );
            sa.assertAll();
            logger.info("Repay loan without authentication test passed.");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_without_authentication failed.", e);
            throw e;
        }
    }


    @TestRails(id = {"2678"})
    @Test(enabled = false, priority = 12, groups = {"regression","loans"}, dependsOnMethods = "test_disburseLoan_with_valid_payment_id_on_current_user")
    public void test_repay_loan_without_pincodeToken(ITestContext context) throws InterruptedException {
        try {
            // Initialize the repay loan payload
            RepayLoan = new Repay_loan_Payload();
            RepayLoan.setAmount(BigDecimal.valueOf(min_loan_amount));
            RepayLoan.setpayment_method_id(payment_method_id);

            // Call the repay loan API without authentication tokens
            Response response = loans_module_helpers.Repay_Loan(RepayLoan, loanid, BearerToken, "", UserId);
            Assert.assertEquals(response.getStatusCode(), 401, "Repay loan request without authentication should fail.");
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("error_code"), "1009" );
            sa.assertEquals(jsonPath.getString("details"), "Invalid token" );
            sa.assertAll();
            logger.info("Repay loan without authentication test passed.");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_without_authentication failed.", e);
            throw e;
        }
    }




    @TestRails(id={"2544"})
    @Test(priority = 12,groups ={"regression","loans"}, dependsOnMethods = "test_disburseLoan_with_valid_payment_id_on_current_user")
    public void test_repay_loan_with_invalid_or_existing_pincode_token(ITestContext context){
     String   pincodeToken=PincodeToken+faker.hashCode();
        RepayLoan=new Repay_loan_Payload();
        RepayLoan.setAmount((repay_amount));
        RepayLoan.setpayment_method_id(payment_method_id);
        Response response= loans_module_helpers.Repay_Loan(RepayLoan,loanid,BearerToken,pincodeToken,UserId);
        

        try {
            Assert.assertEquals(response.getStatusCode(),401);
// Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("details"), "Invalid pincode token" );
            sa.assertEquals(jsonPath.getString("error_code"), "1028" );
            logger.info("***repaying loan with invalid Pincode  Token*******");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_with_invalid_or_existing_pincode_token failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }



    @TestRails(id={"2545"})
    @Test(priority = 12,groups ={"regression","loans"}, dependsOnMethods = "test_disburseLoan_with_valid_payment_id_on_current_user")
    public void test_repay_loan_with_invalid_user_id(ITestContext context){
        String invaliduserid=UserId+faker.hashCode();

        RepayLoan=new Repay_loan_Payload();
        RepayLoan.setAmount((repay_amount));
        RepayLoan.setpayment_method_id(payment_method_id);
        Response response= loans_module_helpers.Repay_Loan(RepayLoan,loanid,BearerToken,PincodeToken,invaliduserid);
        

        try {
            Assert.assertEquals(response.getStatusCode(),401);
// Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            SoftAssert sa=new SoftAssert();
            sa.assertEquals(jsonPath.getString("errorMessage"), "Invalid auth credentials" );
            sa.assertEquals(jsonPath.getString("error_code"), "3018" );
            logger.info("***repaying loan with invalid user*******");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_with_invalid_user_id failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id = {"2530", "2509"})
    @Test(priority = 13, groups = {"regression", "smoke","loans"}, dependsOnMethods = "test_disburseLoan_with_valid_payment_id_on_current_user")
    public void test_repay_loan_with_part_payment_amount(ITestContext context) throws InterruptedException {

        // Initialize the repay loan payload
        RepayLoan = new Repay_loan_Payload();
        RepayLoan.setAmount(BigDecimal.valueOf(min_loan_amount));
        RepayLoan.setpayment_method_id(payment_method_id);

        // Call the repay loan API
        Response response = loans_module_helpers.Repay_Loan(RepayLoan, loanid, BearerToken, PincodeToken, UserId);
        Assert.assertEquals(response.getStatusCode(), 202, "Repay loan request failed. Expected status code 202.");

        // Poll for loan state and status
        int maxWaitTime = 100; // Maximum wait time in seconds
        int pollInterval = 1; // Polling interval in seconds
        int elapsedTime = 0;
        boolean conditionsMet = false;
        Response getLoanDetailsResponse = null;

        while (elapsedTime < maxWaitTime) {
            getLoanDetailsResponse = loans_module_helpers.GetLoanByLoanID("FULL", loanid, BearerToken, PincodeToken, UserId);

            if (getLoanDetailsResponse.getStatusCode() == 200) {
                JsonPath loanDetailsJsonPath = getLoanDetailsResponse.jsonPath();
                String loanState = loanDetailsJsonPath.getString("loan_state");
                String status = loanDetailsJsonPath.getString("status");

                if ("ACTIVE".equalsIgnoreCase(loanState) && "OPEN".equalsIgnoreCase(status)) {
                    conditionsMet = true;
                    break;
                }
            }
            Thread.sleep(pollInterval * 1000);
            elapsedTime += pollInterval;
            pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
        }

        try {
            // Assert final loan state and status
            Assert.assertTrue(conditionsMet, "Loan did not transition to OPEN and ACTIVE within the allowed time.");

            logger.info("Repay loan using part repayment amount was successful.");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_with_part_payment_amount failed. Response: {}",
                    getLoanDetailsResponse != null ? getLoanDetailsResponse.getBody().asPrettyString() : "No response available");
            throw e;
        }
    }

    @TestRails(id = {"2586", "2509"})
    @Test(priority = 13, groups = {"regression", "smoke","loans"}, dependsOnMethods = "test_repay_loan_with_part_payment_amount")
    public void test_repay_loan_with_full_repay_amount(ITestContext context) throws InterruptedException {

        // Initialize the repay loan payload
        RepayLoan = new Repay_loan_Payload();
        RepayLoan.setAmount((repay_amount));
        RepayLoan.setpayment_method_id(payment_method_id);

        // Call the repay loan API
        Response response = loans_module_helpers.Repay_Loan(RepayLoan, loanid, BearerToken, PincodeToken, UserId);
        Assert.assertEquals(response.getStatusCode(), 202, "Repay loan request failed. Expected status code 202.");

        // Poll for loan state and status
        int maxWaitTime = 100; // Maximum wait time in seconds
        int pollInterval = 1; // Polling interval in seconds
        int elapsedTime = 0;
        boolean conditionsMet = false;
        Response getLoanDetailsResponse = null;

        while (elapsedTime < maxWaitTime) {
            getLoanDetailsResponse = loans_module_helpers.GetLoanByLoanID("FULL", loanid, BearerToken, PincodeToken, UserId);

            if (getLoanDetailsResponse.getStatusCode() == 200) {
                JsonPath loanDetailsJsonPath = getLoanDetailsResponse.jsonPath();
                String loanState = loanDetailsJsonPath.getString("loan_state");
                String status = loanDetailsJsonPath.getString("status");

                if ("CLOSED".equalsIgnoreCase(loanState) && "COMPLETED_PAID_OFF".equalsIgnoreCase(status)) {
                    conditionsMet = true;
                    break;
                }
            }
            Thread.sleep(pollInterval * 1000);
            elapsedTime += pollInterval;
            pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
        }

        try {
            // Assert final loan state and status
            Assert.assertTrue(conditionsMet, "Loan did not transition to COMPLETED_PAID_OFF and CLOSED within the allowed time.");

            logger.info("Repay loan using the full repayment amount was successful.");
        } catch (AssertionError e) {
            logger.error("Test test_repay_loan_with_full_repay_amount failed. Response: {}",
                    getLoanDetailsResponse != null ? getLoanDetailsResponse.getBody().asPrettyString() : "No response available");
            throw e;
        }
    }

}
