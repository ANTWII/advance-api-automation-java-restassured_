package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.change_pin_code_module_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import payload.Pincode_Payload;

public class ChangePinCodeTests  extends BaseConfig {


    Pincode_Payload PinPayload;
    private final Faker faker = new Faker();

    @TestRails(id={"2572"})
    @Test(priority = 1, groups = {"regression", "smoke","changepincode"}, dependsOnGroups = "kyc")
    public void test_validate_change_pincode_with_valid_inputs(ITestContext context) {

        PinPayload=new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);

        Response response = change_pin_code_module_helpers.ValidateChangePincode(PinPayload, UserId, PincodeToken, BearerToken, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            Assert.assertNotNull(response.jsonPath().get("reset_token"), "Reset token should not be null");
            logger.info("*** Pincode successfully validated ***");
        } catch (AssertionError e) {
            logger.error("test_validate_change_pincode_with_valid_inputs failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2575"})
    @Test(priority = 2, groups = {"regression","changepincode"},dependsOnGroups = "kyc")
    public void test_validate_change_pincode_with_empty_pincode() {
        PinPayload=new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(""); // Invalid pincode

        Response response = change_pin_code_module_helpers.ValidateChangePincode(PinPayload, UserId, PincodeToken, BearerToken, null);

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertNotNull(response.jsonPath().get("details"), "Wrong pincode entered");

            logger.info("*** empty  pincode test passed ***");
        } catch (AssertionError e) {
            logger.error("test_validate_change_pincode_with_empty_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


    @TestRails(id={"2576"})
    @Test(priority = 2, groups = {"regression","changepincode"},dependsOnGroups = "kyc")
    public void test_validate_change_pincode_with_wrong_pincode() {
        PinPayload=new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode("010101"); // wrong pincode

        Response response = change_pin_code_module_helpers.ValidateChangePincode(PinPayload, UserId, PincodeToken, BearerToken, null);

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertNotNull(response.jsonPath().get("details"), "Wrong pincode entered");

            logger.info("*** wrong pincode test passed ***");
        } catch (AssertionError e) {
            logger.error("test_validate_change_pincode_with_wrong_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }



    @TestRails(id={"2577"})
    @Test(priority = 3, groups = {"regression","changepincode"},dependsOnGroups = "kyc")
    public void test_validate_change_pincode_with_invalidtoken(ITestContext context) {
        PinPayload=new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);
        String bearerToken=BearerToken+faker.hashCode();

        BearerToken=bearerToken;

        Response response = change_pin_code_module_helpers.ValidateChangePincode(PinPayload, UserId, PincodeToken, BearerToken, context);

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
          Assert.assertNotNull(response.jsonPath().get("details"), "Invalid token");

            logger.info("*** Invalid token test passed ***");
        } catch (AssertionError e) {
            logger.error("test_validate_change_pincode_with_invalidtoken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2578"})
    @Test(priority = 5, groups = {"regression","changepincode"},dependsOnGroups = "kyc")
    public void test_validate_change_pincode_with_invalid_user_id() {
        Pincode_Payload PinPayload = new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);

        String invalidUserId = "InvalidUserId";
        UserId=invalidUserId;
        Response response = change_pin_code_module_helpers.ValidateChangePincode(PinPayload, UserId, PincodeToken, BearerToken, null);

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            logger.info("*** Invalid user ID test passed ***");
        } catch (AssertionError e) {
            logger.error("test_validate_change_pincode_with_invalid_user_id failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }




    @TestRails(id={"2573"})
    @Test(priority = 5,groups = {"regression","smoke","changepincode"},dependsOnMethods = "test_validate_change_pincode_with_valid_inputs")
    public void test_set_change_pincode_with_valid_inputs(ITestContext context){



        PinPayload=new Pincode_Payload();
        PinPayload.setauth_token(reset_token);
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);

        Response response= change_pin_code_module_helpers.SetChangePincode(PinPayload,UserId,PincodeToken,BearerToken,context);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***pincode successfully set *******");
        } catch (AssertionError e) {
            logger.error("test_set_change_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    @TestRails(id={"2579"})
    @Test(priority = 6, groups = {"regression","changepincode"},dependsOnMethods = "test_validate_change_pincode_with_valid_inputs")
    public void test_set_change_pincode_with_invalid_reset_token() {
        String Reset_token=reset_token+faker.hashCode();

        reset_token=Reset_token;

        PinPayload=new Pincode_Payload();
        PinPayload.setauth_token(reset_token);
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);

        Response response = change_pin_code_module_helpers.SetChangePincode(PinPayload, UserId, PincodeToken, BearerToken, null);

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            Assert.assertEquals(response.jsonPath().get("details"), "invalid change pincode token");

            logger.info("*** Invalid token test passed ***");
        } catch (AssertionError e) {
            logger.error("test_set_change_pincode_with_invalid_token failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    @TestRails(id={"2580"})
    @Test(priority = 6, groups = {"regression","changepincode"},dependsOnMethods = "test_validate_change_pincode_with_valid_inputs")
    public void test_set_change_pincode_with_empty_resetToken() {
        PinPayload=new Pincode_Payload();
        PinPayload.setauth_token("");
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);

        Response response = change_pin_code_module_helpers.SetChangePincode(PinPayload, UserId, PincodeToken, BearerToken, null);

        try {
            Assert.assertEquals(response.getStatusCode(), 400);
            logger.info("*** empty reset token fields test passed ***");
        } catch (AssertionError e) {
            logger.error("test_set_change_pincode_with_empty_resetToken failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

//bug created for this
    @TestRails(id={"2581"})
    @Test(enabled = true, priority = 6, groups = {"regression","changepincode"},dependsOnMethods = "test_validate_change_pincode_with_valid_inputs")
    public void test_set_change_pincode_with_invalid_pincode(ITestContext context) {
        PinPayload=new Pincode_Payload();
        PinPayload.setauth_token(reset_token);
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode("Cn33494940");

        Response response = change_pin_code_module_helpers.SetChangePincode(PinPayload, UserId, PincodeToken, BearerToken, context);


        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();
        SoftAssert sa=new SoftAssert();



        try {
            sa.assertEquals(jsonPath.getString("details"), "Invalid pincode format");
            sa.assertEquals(jsonPath.getString("error_code"), "1077");
            Assert.assertEquals(response.getStatusCode(), 400);
            sa.assertAll(); //mandatory for soft assert
            logger.info("*** invalid  reset token test passed ***");
        } catch (AssertionError e) {
            logger.error("test_set_change_pincode_with_invalid_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }
//bug created for this
    @TestRails(id={"2582"})
    @Test(enabled = true, priority = 6, groups = {"regression","changepincode"},dependsOnMethods = "test_validate_change_pincode_with_valid_inputs")
    public void test_set_change_pincode_with_empty_pincode(ITestContext context) {
        PinPayload=new Pincode_Payload();
        PinPayload.setauth_token(reset_token);
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode("");

        Response response = change_pin_code_module_helpers.SetChangePincode(PinPayload, UserId, PincodeToken, BearerToken, context);

        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();
        SoftAssert sa=new SoftAssert();



        try {
            sa.assertEquals(jsonPath.getString("details"), "Empty Pincode field");
            sa.assertEquals(jsonPath.getString("error_code"), "4007");
            Assert.assertEquals(response.getStatusCode(), 400);
            sa.assertAll(); //mandatory for soft assert

            logger.info("*** empty  token test passed ***");
        } catch (AssertionError e) {
            logger.error("test_set_change_pincode_with_empty_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }



    @TestRails(id={"2583"})
    @Test(priority = 6, groups = {"regression","changepincode"},dependsOnMethods = "test_validate_change_pincode_with_valid_inputs")
    public void test_set_change_pincode_with_invalid_user_id() {

        PinPayload=new Pincode_Payload();
        PinPayload.setauth_token(reset_token);
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);

        String invalidUserId=UserId+faker.hashCode();
        Response response = change_pin_code_module_helpers.SetChangePincode(PinPayload, invalidUserId, PincodeToken, BearerToken, null);

        try {
            Assert.assertEquals(response.getStatusCode(), 401);
            logger.info("*** Invalid user ID test passed ***");
        } catch (AssertionError e) {
            logger.error("test_set_change_pincode_with_invalid_user_id failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }


}
