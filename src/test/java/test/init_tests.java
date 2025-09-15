package test;
import helpers.UserManagement_Helpers.*;
import com.github.javafaker.Faker;
import config.BaseConfig;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import payload.*;

import static utilities.GenerateQuestionAnswers.generateAnswer;
import static utilities.WalletNetworkHelper.generatePhoneNumber;

public class init_tests  extends BaseConfig {


    USSD_Payload USSDPayload=new USSD_Payload();
    Otp_Payload Payload=new Otp_Payload();
    private  Faker faker = new Faker();
   String phoneNumber ;
    private  String  BearerToken;


    payload.Users_Payload Users_Payload;
    notifications_Payload Notice_Payload;

    Question_Payload ques;
    private String PincodeToken;
    private String  UserId;


    //Faker faker = new Faker();
    @TestRails(id={"2467"})
    @Test(priority = 1,groups ={"regression","smoke","init"})
    public void testSendOtp(ITestContext context){
        String country = (String) context.getSuite().getAttribute("country");
         phoneNumber =generatePhoneNumber(country,faker);

        Payload.setPhone_number(phoneNumber);

        logger.info("*** Validating Send OTP *******");
        Response response= otp_module_helpers.SendOtp(Payload,context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),202);



        logger.info("***  OTP Sent  and  Validated *******");

    }

    @TestRails(id={"2468"})
    @Test(priority = 3,groups ={"regression","smoke","init"},dependsOnMethods = "test_generate_OTP",description="this test depends on testGenerateOTP ")
    public void testVerifyOtp(ITestContext context){

        String code = (String) context.getSuite().getAttribute("otp");
        String phoneNumber = (String) context.getSuite().getAttribute("phonenumber");
        logger.info("*** Validating Verify OTP *******");

        Payload.setPhone_number(phoneNumber);
        Payload.setCode(code);
        Response response= otp_module_helpers.VerifyOtp(Payload,context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),200);



        logger.info("*** Verify OTP  Validated *******");

    }



    /**
     *Test case to Generat OTP
     */
    @TestRails(id={"2469"})

    @Test(priority = 2,groups = {"regression","smoke","init"}, alwaysRun = true)
    public void test_generate_OTP(ITestContext context){

        /// USSDPayload.setPhoneNumber(phoneNumber);
        JSONObject requestBody=new JSONObject();
        requestBody.put("phone_number",phoneNumber);

        logger.info("*** generating Otp *******");
        Response response= ussd_module_helpers.GenerateOtp(requestBody,XapiKey,context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),200);

        logger.info("***Otp generated *******");
    }

    /**
     *Test case to Validate ussd PinCode
     */
    @TestRails(id={"2470"})
    @Test(priority = 5,groups ={"regression","smoke","init"}, dependsOnMethods = "test_create_user_success",description="this test depends on testCreateUser ")
    public void test_validate_pincode_ussd(ITestContext context){
        String phone_Number=(String) context.getSuite().getAttribute("phonenumber");
        String PinCode=(String) context.getSuite().getAttribute("pincode");

        USSDPayload=new USSD_Payload();
        USSDPayload.setPhone_number(phone_Number);
        USSDPayload.setPincode(PinCode);


        logger.info("*** Validating Pin Code *******");
        Response response= ussd_module_helpers.ValidatePinCode_USSD(USSDPayload,XapiKey,context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),200);

        logger.info("***  Pin Code is Validated *******");

    }
    @TestRails(id={"2479"})
    @Test(priority = 3,groups ={"regression","smoke","init"})
    public void testGetQuestions(ITestContext context){


        logger.debug("*** getting Question *******");
        Response response= questions_modules_helpers.GetQuestions(context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),200);

        logger.info("*** question successfully retrieved and validated *******");

    }

    /**
     *Test case to Create a new User
     */
    @TestRails(id={"2376","2380"})
    @Test(dependsOnMethods = "testGetQuestions",description="this test depends on testGetQuestions and  testVerifyOtp ",priority = 4,groups ={"regression","smoke","init"})
    public void test_create_user_success(ITestContext context){

        String QuestionID=(String) context.getSuite().getAttribute("selectedQuestionID");
        String Question=(String) context.getSuite().getAttribute("selectedQuestion");
        String answer=generateAnswer(Question);
        String  pincode=faker.number().digits(4);
        String  issuer= RandomStringUtils.randomAlphanumeric(10);
        String phoneNumber = (String) context.getSuite().getAttribute("phonenumber");


        Users_Payload=new Users_Payload();
        ques= new Question_Payload();
        ques.setId(QuestionID);
        ques.setRaw_question(Question);
        Users_Payload.setQuestion(ques);
        Users_Payload.setAnswer(answer);
        Users_Payload.setIssuer(issuer);
        Users_Payload.setPincode(pincode);
        Users_Payload.setPhone_number(phoneNumber);

        BearerToken=(String) context.getSuite().getAttribute("BearerToken");
        logger.info("***verifying OTP*******");
        Response response= users_module_helpers.CreateUser(Users_Payload,BearerToken,context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),201);

        logger.info("*** user successfuly created *******");

    }

    /**
     *Test case to test Create User Kyc
     */
    @TestRails(id={"2400","2401"})
    @Test(priority = 6,groups ={"regression","smoke","init"}, dependsOnMethods = "test_validate_pincode_ussd",description="this test depends on validate pincode on ussd")
    public void test_create_userKyc(ITestContext context){
        BearerToken=(String) context.getSuite().getAttribute("BearerToken");
        PincodeToken=(String) context.getSuite().getAttribute("pincode-token");
        UserId=(String) context.getSuite().getAttribute("user_id");
        logger.info("*** Creating  Kyc  *******");
        Response response= kyc_module_helpers.CreateUserKyc(BearerToken,PincodeToken,UserId,context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),201);

        logger.info("*** User   Kyc  successfully created  and validated *******");

    }


    /**
     *Test case to Create a new User
     */
    @TestRails(id={"2457"})
    @Test(dependsOnMethods = "test_validate_pincode_ussd",priority = 7,groups ={"regression","smoke","init"})
    public void test_notifications(ITestContext context){
        String  device_id=faker.number().digits(15);
        String notice_token=faker.lorem().sentence() +faker.number().digits(10);
        String appsflyer_id= faker.internet().ipV4Address();
        String kochava_id=faker.number().digits(30);

        Notice_Payload   = new notifications_Payload();
        Notice_Payload.setNotification_token(notice_token);
        Notice_Payload.setAppsflyer_id(appsflyer_id);
        Notice_Payload.setDevice_id(device_id);
        Notice_Payload.setKochava_id(kochava_id);

        PincodeToken=(String) context.getSuite().getAttribute("pincode-token");
        UserId=(String) context.getSuite().getAttribute("user_id");
        BearerToken=(String) context.getSuite().getAttribute("BearerToken");

        logger.info("***verifying Notifications*******");
        Response response= notification_module_helpers.UpdateNotifications(Notice_Payload,BearerToken,PincodeToken,UserId,context);
        response.then().log().all();

        Assert.assertEquals(response.getStatusCode(),200);

        logger.info("*** Notifications successfuly verified and validated *******");

    }







}
