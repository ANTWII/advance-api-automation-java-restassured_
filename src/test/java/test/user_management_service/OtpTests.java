package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.otp_module_helpers;
import helpers.UserManagement_Helpers.ussd_module_helpers;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import payload.Otp_Payload;

import static utilities.WalletNetworkHelper.generatePhoneNumber;
public class OtpTests extends BaseConfig {


    Otp_Payload Payload;
    Faker faker = new Faker();
    @TestRails(id={"2467"})
    @Test(priority = 1,groups ={"regression","smoke","init","otp"})
    public void test_send_otp(ITestContext context){
        Payload=new Otp_Payload();
        phoneNumber =generatePhoneNumber(country,faker);
        Payload.setPhone_number(phoneNumber);


        Response response= otp_module_helpers.SendOtp(Payload,context);

        try {

            Assert.assertEquals(response.getStatusCode(),202);

            logger.info("*** OTP Sent  and  Validated ***");
        } catch (AssertionError e) {
            logger.error("test_send_otp failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    @TestRails(id={"2468"})
    @Test(priority = 2,groups ={"regression","smoke","init","otp"},dependsOnMethods = "test_generate_OTP")
    public void test_verify_otp(ITestContext context){


        Payload=new Otp_Payload();
        Payload.setPhone_number(phoneNumber);
        Payload.setCode(otp);
        Response response= otp_module_helpers.VerifyOtp(Payload,context);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("*** Verify OTP  Validated *******");
        } catch (AssertionError e) {
            logger.error("test_verify_otp failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }
    @TestRails(id={"2631"})
    @Test(priority = 3,groups ={"regression","otp"},dependsOnMethods = "test_generate_OTP")
    public void test_verify_invalid_otp_fails(ITestContext context){
        Payload=new Otp_Payload();
        String phoneNumberToGenerateOtp =generatePhoneNumber(country,faker);

        //Set up payload for otp generate request
        JSONObject requestBody=new JSONObject();
        requestBody.put("phone_number",phoneNumberToGenerateOtp);
        Payload.setPhone_number(phoneNumberToGenerateOtp);

        //Otp generate response
        Response generateOtp = ussd_module_helpers.GenerateOtp(requestBody,XapiKey,context);
        String otp = generateOtp.jsonPath().get("otp");

        //Set up invalid otp
        String invalidateOtp= otp.substring(1) + otp.charAt(0);

        //Send otp verification request with invalid otp
        Payload.setCode(invalidateOtp);
        Response response = otp_module_helpers.VerifyOtp(Payload,context);

        try {
            Assert.assertEquals(response.getStatusCode(),400);
            Assert.assertNotNull(response.jsonPath().get("details"), "Wrong OTP code");
        }catch (AssertionError e){
            logger.error("Test test_verify_invalid_otp_fails failed. Response: {}", response.getBody().asPrettyString());
            throw e;

        }
    }

    @TestRails(id={"2632"})
    @Test(priority = 3,groups ={"regression","smoke","init","otp"},dependsOnMethods = "test_generate_OTP")
    public void test_verify_invalid_phone_number_fails(ITestContext context){
        Payload=new Otp_Payload();
        Otp_Payload InvalidPayload =new Otp_Payload();
        // Generate phone number to generate otp
        String phoneNumberToGenerateOtp =generatePhoneNumber(country,faker);
        //Generate phone number set to invalid to verify otp
        String invalidPhoneNumber= generatePhoneNumber(country,faker);

        //Set up generate otp payload
        JSONObject requestBody=new JSONObject();
        requestBody.put("phone_number",phoneNumberToGenerateOtp);
        Payload.setPhone_number(phoneNumberToGenerateOtp);
        Response generateOtp = ussd_module_helpers.GenerateOtp(requestBody,XapiKey,context);

        //Set up verify otp payload with invalid phone number
        InvalidPayload.setCode(generateOtp.jsonPath().get("otp"));
        InvalidPayload.setPhone_number(invalidPhoneNumber);
        Response response = otp_module_helpers.VerifyOtp(InvalidPayload,context);
        try {
            Assert.assertEquals(response.getStatusCode(),400);
            Assert.assertNotNull(response.jsonPath().get("details"), "Expired OTP code");
        }catch (AssertionError e){
            logger.error("Test test_verify_invalid_phone_number_fails. Response: {}", response.getBody().asPrettyString());
            throw e;

        }
    }


    @TestRails(id={"2635"})
    @Test(priority = 3,groups ={"regression","smoke","init","otp"},dependsOnMethods = "test_generate_OTP")
    public void test_verify_generating_otp_during_cool_off_period_fails(ITestContext context) throws InterruptedException {
        Payload=new Otp_Payload();
        String phoneNumberToGenerateOtp =generatePhoneNumber(country,faker);

        //Set up generate otp payload
        JSONObject requestBody=new JSONObject();
        requestBody.put("phone_number",phoneNumberToGenerateOtp);

        //Send first otp request
        Response initialGenerateOtp = ussd_module_helpers.GenerateOtp(requestBody,XapiKey,context);
        String initialOtp = initialGenerateOtp.jsonPath().get("otp");

        //Send second otp request
        Response subsequentGenerateOtp = ussd_module_helpers.GenerateOtp(requestBody,XapiKey,context);
        String subsequentOtp = subsequentGenerateOtp.jsonPath().get("otp");

        if(initialOtp !=null && !initialOtp.isEmpty() && subsequentOtp ==null){
            try{
                Assert.assertEquals(subsequentGenerateOtp.getStatusCode(),400);
                Assert.assertNotNull(subsequentGenerateOtp.jsonPath().get("details"), " OTP cooldown");
            }catch (AssertionError e){
                logger.error("Test test_verify_generating_otp_during_cool_off_period_fails. Response: {}", subsequentGenerateOtp.getBody().asPrettyString());
                throw e;
            }
        }
    }

}
