package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.auth_module_helpers;
import helpers.UserManagement_Helpers.change_pin_code_module_helpers;
import helpers.UserManagement_Helpers.kyc_module_helpers;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import payload.Pincode_Payload;

import java.io.File;

import static utilities.GetFileForDocumentCategory.uploadkycfile;


public class Auth_PincodeTests extends BaseConfig {

    Pincode_Payload PinPayload;
    private final Faker faker = new Faker();




    @TestRails(id={"2643"})
    @Test(priority = 1,groups = {"regression","smoke","auth"},dependsOnGroups = "datacollection")
    public void test_Verify_user_reset_pin(ITestContext context){


        Response response= auth_module_helpers.pincodeReset(BearerToken,platform);
        JsonPath jsonPath = response.jsonPath();

        try {

            Assert.assertEquals(response.getStatusCode(),200);
            Assert.assertEquals(jsonPath.getString("verified"), "true");

            logger.info("***pincode successfully resetted *******");
        } catch (AssertionError e) {
            logger.error("test_reset_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    @TestRails(id={"2644"})
    @Test(priority = 2,groups = {"regression","smoke","auth"},dependsOnMethods = "test_Verify_user_reset_pin")
    public void test_create_reset_link(ITestContext context){


        Response response= auth_module_helpers.createResetlink(BearerToken,platform);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***pincode reset link  successfully validated *******");
        } catch (AssertionError e) {
            logger.error("test_create_reset_link failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    @TestRails(id={"2478"})
    @Test(priority = 2,groups = {"regression","smoke","auth"},dependsOnGroups = "datacollection")
    public void test_validate_pincode(ITestContext context){
        PinPayload=new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);


        Response response= auth_module_helpers.ValidatePincode(PinPayload,BearerToken);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***pincode successfully validated *******");
        } catch (AssertionError e) {
            logger.error("test_validate_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    @TestRails(id={"2571"})
    @Test(priority = 2,groups = {"regression","auth"},dependsOnGroups = "datacollection")
    public void test_validate_pincode_with_invalid_BearerToken(ITestContext context){
        PinPayload=new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setPincode(PinCode);

        String bearerToken=BearerToken+faker.hashCode();


        Response response= auth_module_helpers.ValidatePincode(PinPayload,bearerToken);
        String responseBody = response.getBody().asPrettyString();

        try {

            Assert.assertEquals(response.getStatusCode(),401);
            Assert.assertTrue(responseBody.contains("\"details\": \"Invalid token\""), "Response does not contain expected message");
            Assert.assertTrue(responseBody.contains("\"error_code\": 1009"), "Response does not contain expected error code");
            logger.info("***pincode vilidation with invalid tokens failed  *******");
        } catch (AssertionError e) {
            logger.error("test_validate_pincode_with_invalid_Token failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }








    @TestRails(id={"2637"})
    @Test(priority = 3,groups = {"regression","smoke","auth"}, dependsOnMethods = "test_update_user_kyc_v2")
    public void test_validate_user_identity_whiles_resetting_pincode(ITestContext context){




        File fileToUpload=  uploadkycfile("png");

        Response response= auth_module_helpers.ValidateUserIdentityResetPincode(fileToUpload,BearerToken,platform,issuer,nationalId,country,context);
        JsonPath jsonPath = response.jsonPath();

        try {

           Assert.assertEquals(response.getStatusCode(),200);
            Assert.assertNotNull(response.jsonPath().get("reset_token"), "Reset token should not be null");

            logger.info("***pincode successfully resetted *******");
        } catch (AssertionError e) {
            logger.error("ValidateUserIdentityResetPincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
;

    @TestRails(id={"2645"})
    @Test(priority = 4, groups = {"regression", "smoke","auth"}, dependsOnMethods = "test_validate_user_identity_whiles_resetting_pincode")
    public void test_update_auth_pincode(ITestContext context) {

        PinPayload=new Pincode_Payload();
        PinPayload.setIssuer(issuer);
        PinPayload.setauth_token(reset_token);
        PinPayload.setPincode(PinCode);

        Response response = auth_module_helpers.UpdatePincode(PinPayload,BearerToken, context);
      //  String responseBody = response.getBody().asString();

        try {
            Assert.assertEquals(response.getStatusCode(), 200);
            Assert.assertEquals( response.getBody().asPrettyString(), "null");

            logger.info("*** Pincode successfully changed ***");
        } catch (AssertionError e) {
            logger.error("test_update_auth_pincode failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

}
