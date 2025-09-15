package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import helpers.UserManagement_Helpers.ussd_module_helpers;
import okhttp3.CertificatePinner;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import payload.USSD_Payload;

import static org.testng.Assert.assertEquals;
import static utilities.GenerateID.generatedNationID;
import static utilities.WalletNetworkHelper.generatePhoneNumber;

public class USSDTests extends BaseConfig {
    USSD_Payload USSDPayload;
    private final   Faker faker = new Faker();


    /**
     *Test case to Generate OTP
     */
    @TestRails(id={"2469"})

    @Test(priority = 1,groups = {"regression","smoke","init","ussd"}, alwaysRun = true, dependsOnMethods = "test_send_otp")
    public void test_generate_OTP(ITestContext context){

        JSONObject requestBody=new JSONObject();
        requestBody.put("phone_number",phoneNumber);

        Response response= ussd_module_helpers.GenerateOtp(requestBody,XapiKey,context);

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("***Otp generated *******");
        } catch (AssertionError e) {
            logger.error("Test test_generate_OTP failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }



        /**
         *Test case to Validate ussd PinCode
         */
    @TestRails(id={"2470"})
    @Test(priority = 2,groups ={"regression","smoke","init","ussd"}, dependsOnMethods = "test_create_user_success")
    public void test_validate_pincode_ussd(ITestContext context){

        USSDPayload=new USSD_Payload();
        USSDPayload.setPhone_number(phoneNumber);
        USSDPayload.setPincode(PinCode);


        Response response= ussd_module_helpers.ValidatePinCode_USSD(USSDPayload,XapiKey,context);
        JsonPath jsonPath = response.jsonPath();


        try {
            Assert.assertEquals(response.getStatusCode(), 200);

            logger.info("*** Validating Pin Code *******");
        } catch (AssertionError e) {
            logger.error(" test_validate_pincode_ussd failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }



    }
    /**
     *Test case to test Get Login Status
     */
    @TestRails(id={"2471"})
    @Test(priority = 3,groups = {"regression","smoke","ussd"},dependsOnMethods = "test_validate_pincode_ussd")
    public void test_get_login_Status(ITestContext context){


        Response response= ussd_module_helpers.GetLoginStatus(phoneNumber,XapiKey,context);
        

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("***  getting Login Status*******");
        } catch (AssertionError e) {
            logger.error("Test test_get_login_Status failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
    /**
     *Test case to test Ussd Login External
     */
    @TestRails(id={"2472"})
    @Test(priority = 4,groups = {"regression","smoke","ussd"},dependsOnGroups = "kyc")
    public void test_login_to_ussd_with_external_contact(ITestContext context){



        String callerPhoneNumber=generatePhoneNumber(country,faker);

        USSDPayload.setNational_id(nationalId);
        USSDPayload.setCaller_phone_number(callerPhoneNumber);
        USSDPayload.setPhone_number(phoneNumber);
        USSDPayload.setPincode(PinCode);


        Response response= ussd_module_helpers.UssdLoginExternal(USSDPayload,BearerToken,XapiKey,context);
        

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            logger.info("***USSD Login from an external number *******");
        } catch (AssertionError e) {
            logger.error("test_login_to_ussd_with_external_contact failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    @TestRails(id={"2625"})
    @Test(priority = 4, groups = {"regression", "ussd"}, dependsOnMethods = "test_validate_pincode_ussd")
    public void test_validate_pincode_with_invalid_pin_exceeding_max_attempts(ITestContext context) {
        // Generate invalid 4-digit pin
        int fourDigitNumber = faker.number().numberBetween(1000, 10000);
        String invalidPin = String.valueOf(fourDigitNumber);

        // Setup payload
        USSDPayload = new USSD_Payload();
        USSDPayload.setPhone_number(phoneNumber);
        USSDPayload.setPincode(invalidPin);

        SoftAssert sa = new SoftAssert();
        final int maxAttempts = 5;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            logger.info("Invalid pin validation attempt: {}/{}", attempt, maxAttempts);

            Response response = ussd_module_helpers.ValidatePinCode_USSD(USSDPayload, XapiKey, context);
            JsonPath jsonPath = response.jsonPath();

            if (attempt < maxAttempts) {
                // Test attempts 1-4: Should return 400 with "Wrong pincode entered"
                try {
                    sa.assertEquals(response.getStatusCode(), 400,
                            String.format("Attempt %d: Expected status code 400 for invalid pin", attempt));
                    sa.assertEquals(jsonPath.getString("details"), "Wrong pincode entered",
                            String.format("Attempt %d: Expected 'Wrong pincode entered' message", attempt));
                    sa.assertEquals(jsonPath.getString("error_code"), "1008",
                            String.format("Attempt %d: Expected error code 1008", attempt));

                    logger.info("Attempt {}: Invalid pincode correctly rejected", attempt);
                } catch (AssertionError e) {
                    logger.error("Invalid pin validation failed at attempt {}. Response: {}",
                            attempt, response.getBody().asPrettyString());
                    throw e;
                }
            } else {
                // Final attempt (5th): Should return 403 with "Number of attempts exceeded"
                try {
                    sa.assertEquals(response.getStatusCode(), 403,
                            "Final attempt: Expected status code 403 when max attempts exceeded");
                    sa.assertEquals(jsonPath.getString("details"), "Number of attempts exceeded",
                            "Final attempt: Expected 'Number of attempts exceeded' message");
                    sa.assertEquals(jsonPath.getString("error_code"), "1019",
                            "Final attempt: Expected error code 1019 for exceeded attempts");
                    int unlockTime = Integer.parseInt(jsonPath.getString("time_to_unlock"));
                    sa.assertTrue(unlockTime <= 3600,
                            "Final attempt: Expected unlock time to be 3600 seconds or less, but was " + unlockTime);

                    logger.info("Max attempts exceeded: Account successfully locked with 1-hour timeout");
                } catch (AssertionError e) {
                    logger.error("Max attempts exceeded validation failed on final attempt. Response: {}",
                            response.getBody().asPrettyString());
                    throw e;
                }
            }
        }

        sa.assertAll();
    }

    @TestRails(id={"2638"})
    @Test(priority = 4, groups ={"regression","ussd"},dependsOnMethods = "test_update_user_kyc_v2")
    public void test_verify_login_status_fails_with_unregistered_user_phone_number(ITestContext context){
        String invalidPhoneNumber=generatePhoneNumber(country,faker);
        Response response= ussd_module_helpers.GetLoginStatus(invalidPhoneNumber,XapiKey,context);

        try {
            Assert.assertEquals(response.getStatusCode(), 404);
            Assert.assertEquals(response.jsonPath().get("details"), "User not found");
            logger.info("*** Verify login status ussd *******");
        } catch (AssertionError e) {
            logger.error(" test_verify_login_status_with_unregistered_user failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2639"})
    @Test(priority = 4, groups ={"regression","ussd"},dependsOnMethods = "test_update_user_kyc_v2")
    public void test_validate_pincode_with_invalid_phone_number(ITestContext context){
        USSDPayload=new USSD_Payload();
        USSDPayload.setPhone_number(generatePhoneNumber(country,faker));
        USSDPayload.setPincode(PinCode);
        Response response= ussd_module_helpers.ValidatePinCode_USSD(USSDPayload,XapiKey,context);

        try {
            Assert.assertEquals(response.getStatusCode(), 404);
            Assert.assertEquals(response.jsonPath().get("details"), "User not found");
            logger.info("*** Validating Pin Code ussd *******");
        } catch (AssertionError e) {
            logger.error(" test_validate_pincode_with_invalid_phone_number failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }
    @TestRails(id={"2640"})
    @Test(priority = 4, groups ={"regression","ussd"},dependsOnMethods = "test_update_user_kyc_v2")
    public void test_verify_login_from_external_number_fails_with_invalid_phone_number(ITestContext context){
        USSDPayload.setNational_id(nationalId);
        USSDPayload.setCaller_phone_number(generatePhoneNumber(country,faker));
        USSDPayload.setPhone_number(generatePhoneNumber(country,faker));
        USSDPayload.setPincode(PinCode);
        Response response= ussd_module_helpers.UssdLoginExternal(USSDPayload,BearerToken,XapiKey,context);
        try {
            Assert.assertEquals(response.getStatusCode(), 404);
            Assert.assertEquals(response.jsonPath().get("details"), "User not found");
            logger.info("*** verify login from external number *******");
        } catch (AssertionError e) {
            logger.error(" test_verify_login_from_external_number_fails_with_invalid_phone_number failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2641"})
    @Test(priority = 4, groups ={"regression","smoke","ussd"},dependsOnMethods = "test_update_user_kyc_v2")
    public void test_verify_login_from_external_number_fails_with_invalid_pincode(ITestContext context){
        USSDPayload.setNational_id(nationalId);
        USSDPayload.setCaller_phone_number(generatePhoneNumber(country,faker));
        USSDPayload.setPhone_number(phoneNumber);
        USSDPayload.setPincode(String.valueOf(PinCode.hashCode()));


        Response response= ussd_module_helpers.UssdLoginExternal(USSDPayload,BearerToken,XapiKey,context);
        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertEquals(response.jsonPath().get("details"), "Wrong pincode entered");

            logger.info("*** verify login from external number *******");
        } catch (AssertionError e) {
            logger.error(" test_verify_login_from_external_number_fails_with_invalid_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2642"})
    @Test(priority = 4, groups ={"regression","ussd"},dependsOnMethods = "test_update_user_kyc_v2")
    public void test_verify_login_from_external_number_fails_with_invalid_national_id_number(ITestContext context){
        String callerPhoneNumber=generatePhoneNumber(country,faker);

        USSDPayload.setNational_id(generatedNationID(country));
        USSDPayload.setCaller_phone_number(callerPhoneNumber);
        USSDPayload.setPhone_number(phoneNumber);
        USSDPayload.setPincode(PinCode);


        Response response= ussd_module_helpers.UssdLoginExternal(USSDPayload,BearerToken,XapiKey,context);
        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertEquals(response.jsonPath().get("details"), "invalid national id number was provided");

            logger.info("*** verify login from external number *******");
        } catch (AssertionError e) {
            logger.error(" test_verify_login_from_external_number_fails_with_invalid_national_id_number failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }





}
