package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.users_module_helpers;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import payload.Location_Payload;
import payload.Question_Payload;
import payload.Users_Payload;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.*;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static utilities.GenerateFakeImage.generateFakeImage;
import static utilities.GenerateQuestionAnswers.*;

public class UsersTests extends BaseConfig {

    Users_Payload Users_Payload;
    Question_Payload ques;
    Location_Payload location;
    private final   Faker faker = new Faker();


    private void skipUpdateProfilePicTests() {
        if ("zm".equalsIgnoreCase(country)) {
            throw new SkipException("Skipping test_create_valid_score_documents for Zambia.");
        }
    }

    /**
     *Test case to Update User Location
     */
    @TestRails(id={"2476"})
    @Test(dependsOnMethods = "test_update_notifications",priority = 1,groups ={"regression","smoke"})
    public void test_update_user_location(ITestContext context){



        double longitude = faker.number().randomDouble(6, -180, 180);
        double latitude = faker.number().randomDouble(6, -90, 90);

        location=new Location_Payload();
        location.setLongitude(longitude);
        location.setLatitude(latitude);



        Response response= users_module_helpers.UpdateUserLocation(location,BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("*****user Location successfully updated and validated*****");
        } catch (AssertionError e) {
            logger.error("test_update_user_location failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    /**
     *Test case to Create a new User
     * User-CreateUser_Successful create a user
     * User-CreateUser_Verify 201 Status Code for Successfully  Creating a User
     */
    @TestRails(id={"2376","2380"})
    @Test(enabled = true,dependsOnMethods = "test_get_questions",priority = 1,groups ={"regression","smoke","init","users"})
    public void test_create_user_success(ITestContext context){


        String answer=generateAnswer(Question);
        String  pincode=faker.number().digits(4);
        String  issuer= RandomStringUtils.randomAlphanumeric(10);


        Users_Payload=new Users_Payload();
        ques= new Question_Payload();
        ques.setId(QuestionID);
        ques.setRaw_question(Question);
        Users_Payload.setQuestion(ques);
        Users_Payload.setAnswer(answer);
        Users_Payload.setIssuer(issuer);
        Users_Payload.setPincode(pincode);
        Users_Payload.setPhone_number(phoneNumber);


        Response response= users_module_helpers.CreateUser(Users_Payload,BearerToken,context);
        try {
            if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {
                // Check for existing user scenario
                Assert.assertEquals(response.getStatusCode(), 400, "Expected HTTP status 400 for existing user");
                String responseBody = response.getBody().asPrettyString();
                Assert.assertTrue(responseBody.contains("\"details\": \"Phone number already exists\""), "Response does not contain expected message");
                Assert.assertTrue(responseBody.contains("\"error_code\": 1001"), "Response does not contain expected error code");
                logger.info("*** User creation failed as expected due to existing phone number ***");
            } else {
                // Check for new user creation
                Assert.assertEquals(response.getStatusCode(), 201, "Expected HTTP status 201 for new user");
                logger.info("*** User successfully created and validated ***");
            }
        } catch (AssertionError e) {
            logger.error("test_create_user_success failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

    /**
     *Test case to get User by JWT
     * User-Get UserJwt-Get User Information via JWT
     * User-Get UserJwt_Verify 200 Status Code for Getting User Information via JWT

     * test waits for  seconds till KYC verified is true
     */



    @TestRails(id={"2377","2379","2606"})
    @Test(priority = 1, groups = {"regression", "smoke","users"}, dependsOnMethods = "test_update_user_kyc_v2")
    public void test_get_user_me(ITestContext context) throws InterruptedException {



            Response   response = users_module_helpers.GetUserByJwt(BearerToken, PincodeToken,context);
                // Parse the JSON response
                JsonPath jsonPath = response.jsonPath();

        try {
            // Ensure that the status code is 200 and kyc_verified is true
            assertEquals(response.getStatusCode(), 200);
            Assert.assertTrue(jsonPath.getString("status.status").equalsIgnoreCase("Active"), "User KYC status should be Active");

            Assert.assertTrue(jsonPath.getBoolean("kyc_verified"), "Expected kyc_verified to be true");
            // Schema validation
            response.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("getUser_me_Schema.json"));

            logger.info("*** get user-me successfully retrieved and validated *******");
        } catch (AssertionError e) {
            logger.error("test_get_user_me failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }





    /**
     *Test case get a user using the user ID
     */
    @TestRails(id={"2378"})
    @Test(priority = 3,groups ={"regression","smoke","users"}, dependsOnMethods = "test_update_user_kyc_v2",description="tests runs after kyc tests")
    public void test_get_user_by_userID(ITestContext context){

        Response response= users_module_helpers.GetUser_UserID(BearerToken,PincodeToken,UserId);
        assertEquals(response.getStatusCode(),200);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***getting user using the user id successfully validated *******");
        } catch (AssertionError e) {
            logger.error("test_get_user_by_userID failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }
    /**
     *Test case list existing wrib users from Contacts
     * 233247439693,233203634793 are wrib users
     */
    @TestRails(id={"2517"})
    @Test(priority = 3,groups ={"regression","smoke","users"}, dependsOnMethods = "test_update_user_kyc_v2",description="Test runs after KYC")
    public void test_list_wrib_users_from_Existing_contacts(ITestContext context){

        String requestBody="[233208496984,233245135287,233247439693,233203634793]";  // 233247439693,233203634793 are wrib users

        Response response= users_module_helpers.GetwribUsersFromContacts(requestBody,BearerToken,PincodeToken,UserId);



        try {

            Assert.assertEquals(response.getStatusCode(),200);
            // Extracting response  body as a List
            JsonPath jsonPath = response.jsonPath();
            List<String> responseBodyList = jsonPath.getList("$");

            // Extracting request body as a List
            // Remove the square brackets
            String trimmedRequestBody = requestBody.substring(1, requestBody.length() - 1);

            // Split the string by commas
            String[] splitArray = trimmedRequestBody.split(",");

            // Convert the array to a list
            List<String> requestBodyList = new ArrayList<>(Arrays.asList(splitArray));


            // Using SoftAssert
            SoftAssert sa = new SoftAssert();

            for (String phoneNumber : responseBodyList) {
                phoneNumber=phoneNumber.replaceAll("\\s", "");
                sa.assertTrue(requestBodyList.contains(phoneNumber), "Phone number " + phoneNumber + " is not found in request body");
            }

            // Assert all
            sa.assertAll();

            logger.info("***list wrib users from Existing contacts successfully validated *******");
        } catch (AssertionError e) {
            logger.error("test_list_wrib_users_from_Existing_contacts failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }

    /**
     *Test case list existing wrib users from Contacts
     * there is no wrib contact from the list
     */
    @TestRails(id={"2535"})
    @Test(priority = 3,groups ={"regression","users"}, dependsOnMethods = "test_update_user_kyc_v2",description="Test runs after KYC ")
    public void test_list_wrib_users_from_Non_Existing_contacts(){

        String requestBody="[]";

        Response response= users_module_helpers.GetwribUsersFromContacts(requestBody,BearerToken,PincodeToken,UserId);


        try {

            assertEquals(response.getStatusCode(),200);

            // Extracting response  body as a List
            JsonPath jsonPath = response.jsonPath();
            // Get the list from the JSON response
            List<?> responseBodyList = jsonPath.getList("$");
            // Assert that the list is empty
            assertTrue(responseBodyList.isEmpty(), "The response body should be an empty array.");
            logger.info("***list wrib users from Non_Existing contacts successfully retrieved and validated***");
        } catch (AssertionError e) {
            logger.error("test_list_wrib_users_from_Non_Existing_contacts failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    /**
     *Test case toUpdate a User
     */
    @TestRails(id={"2473"})
    @Test(dependsOnMethods = "test_validate_pincode_ussd",priority = 4,groups ={"regression","smoke","users"})
    public void test_update_user(ITestContext context) throws FileNotFoundException {


        String  email=faker.internet().emailAddress();

        //open file Location
        File f=new File("src/test/java/payload/UpdateUser.json");

        //open file using file reader
        FileReader fr=new FileReader(f);
        JSONTokener jt=new JSONTokener(fr);
        JSONObject requestBody=new JSONObject(jt);
      //  update email
        requestBody.put("email",email);


        Response response= users_module_helpers.UpdateUser(requestBody,BearerToken,PincodeToken,UserId);


        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***Update user  validated and works as expected ****");
        } catch (AssertionError e) {
            logger.error("test_update_user failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    /**
     *Test case to Update Profile Picture
     */
    @TestRails(id={"2381","2382"})

    @Test(dependsOnMethods = "test_update_user_kyc_v2",description="test runs after kyc ",priority = 5,groups ={"regression","smoke","users"})

    public void test_update_profile_picture(){
        skipUpdateProfilePicTests();
        // Define the directory where the fake image file will be created
        String directoryPath = "testData/";

        // Create the directory if it doesn't exist
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdir();
        }

        // Generate a fake image profile picture
        String fakeImageFileName = "ProfilePic_image.png"; // You can change the file name and extension if needed
        generateFakeImage(fakeImageFileName, directoryPath);
        File fileToUpload = new File("testData/ProfilePic_image.png");

            Response response= users_module_helpers.UpdateProfilePicture(fileToUpload,BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***Updated  user profile picture****");
        } catch (AssertionError e) {
            logger.error("test_update_profile_picture failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
    /**
     *Test case to Delete Profile Picture
     */
    @TestRails(id={"2474"})

    @Test(dependsOnMethods = "test_update_profile_picture",description="this test depends testUpdateProfilePicture ",priority = 6,groups ={"regression","users"})
    public void test_delete_profile_picture(ITestContext context){

        Response response= users_module_helpers.DeleteProfilePicture(BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***user profile picture successfully removed****");
        } catch (AssertionError e) {
            logger.error("test_delete_profile_picture failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
    /**
     *Test case to Get User Kyc Verified, when update kyc is true
     */
    @TestRails(id={"2475","2516"})
    @Test(dependsOnGroups = "kyc",priority = 5,groups ={"regression","smoke","users"})
    public void test_get_user_kyc_verified_true(ITestContext context){


        Response response= users_module_helpers.GetUserKycVerified(BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);
            // Assert that the response body is true
            String responseBody = response.body().asString();
            Assert.assertEquals(responseBody, "true");

            logger.info("***test get user kyc_verified successfully validated *******");
        } catch (AssertionError e) {
            logger.error("test_get_user_kyc_verified_true failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }
    /**
     *Test case to Get User Kyc Verified, when update kyc is false
     */
    @TestRails(id={"2514","2515"})
    @Test(dependsOnGroups = "kyc",description="Test runs before kyc is verified ",priority = 5,groups ={"regression","smoke","users"})
    public void test_get_user_kyc_verified(ITestContext context){

        Response response= users_module_helpers.GetUserKycVerified(BearerToken,PincodeToken,UserId);

        try {
            // Verify that the status code is 200
            assertEquals(response.getStatusCode(), 200, "Expected HTTP status 200");

            String responseBody = response.body().asString();

            // Condition to check if the user is existing or new
                // For existing users, expect response body to be "true"
                Assert.assertEquals(responseBody, "true", "Expected KYC verification status to be true for existing users");
                logger.info("*** KYC verification status is true for existing user as expected ***");

        } catch (AssertionError e) {
            logger.error("test_get_user_kyc_verified_false failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }



}
