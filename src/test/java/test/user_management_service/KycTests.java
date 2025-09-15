package test.user_management_service;

import com.github.javafaker.Faker;
import config.BaseConfig;
import helpers.UserManagement_Helpers.kyc_module_helpers;
import helpers.UserManagement_Helpers.users_module_helpers;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.json.JSONException;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utilities.GenerateKYC;
import jdk.jfr.Description;

import java.io.*;
import java.util.Map;

import java.io.File;

import static utilities.GetFileForDocumentCategory.*;
import utilities.DataProviders;
import static utilities.WalletNetworkHelper.getExpectedNetwork;

public class KycTests extends BaseConfig {
    // Faker instance for generating mock data
    private final Faker faker = new Faker();
    private static boolean testARan = false;

    // ----------------------- Data Providers ----------------------- //

    @DataProvider(name="KYCUploadData")
    public Object[][] KYCUploadData() {
        return new Object[][]{
                {Map.of("IDtype", "ID", "file", "jpg")},
                {Map.of("IDtype", "SELFIE", "file", "png")},
           //    {Map.of("IDtype", "SELFIE", "file", "jpg")},
                {Map.of("IDtype", "ID_FRONT", "file", "png")},
                {Map.of("IDtype", "ID_BACK", "file", "jpg")},
        };
    }


    /**
     * Data provider for invalid KYC file uploads.
     */
    @DataProvider(name = "InvalidKYCUploadData")
    public Object[][] InvalidKYCUploadData() {
        return new Object[][]{
                {Map.of("IDtype", "ID", "file", "gif")}, // Unsupported gif file
                {Map.of("IDtype", "SELFIE", "file", "bmp")}, // Unsupported bmp format
                {Map.of("IDtype", "SELFIE", "file", "pdf")}, // Unsupported PDF format
                {Map.of("IDtype", "ID_FRONT", "file", "txt")}, // Unsupported TXT format
                {Map.of("IDtype", "ID_FRONT", "file", "emptyzip")}, // Unsupported emptyzip format
                {Map.of("IDtype", "ID_BACK", "file", "illegalzip")},
        };
    }

    @DataProvider(name="KYC_Update")
    public Object[][] KYC_Update() {
        return new Object[][]{
                {Map.of("submit", "false")},
                {Map.of("submit", "true")},
        };
    }

    private void skipNonMtnUsers() {
        String getUserPhoneNetwork = phoneNumber.replace("233", "0").replaceAll("\\s", "");
        String network  = getExpectedNetwork(getUserPhoneNetwork,country);
        if (!("GH".equalsIgnoreCase(country) && "MTN".equalsIgnoreCase(network))) {
            throw new SkipException("Non-MTN user");

        }
    }


    /**
     *Test case to test Create User Kyc
     */
    @TestRails(id={"2400","2401"})
    @Test(priority = 1,groups ={"regression","smoke","kyc"}, dependsOnMethods = "test_validate_pincode_ussd",description="this test depends on validate pincode on ussd")
    public void test_Create_User_Kyc(ITestContext context){


        Response response= kyc_module_helpers.CreateUserKyc(BearerToken,PincodeToken,UserId,context);



        try {
            if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {

                // Check for existing user KYC scenario
                Assert.assertEquals(response.getStatusCode(), 400, "Expected HTTP status 400 for existing user KYC");
                String responseBody = response.getBody().asPrettyString();
                Assert.assertTrue(responseBody.contains("\"details\": \"User KYC already exists\""), "Response does not contain expected message");
                Assert.assertTrue(responseBody.contains("\"error_code\": 1016"), "Response does not contain expected error code");
                logger.info("*** KYC creation failed as expected due to existing KYC record ***");
            } else {
                // Check for new KYC creation

                Assert.assertEquals(response.getStatusCode(), 201, "Expected HTTP status 201 for new user KYC");
                logger.info("*** KYC successfully created and validated ***");
            }
        } catch (AssertionError e) {
            logger.error("test_Create_User_Kyc failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }



    }


    /**
     *Test case to test List Kyc
     */
    @TestRails(id={"2398","2399"})
    @Test(priority = 1,groups ={"regression","smoke","kyc"},dependsOnMethods = "test_Create_User_Kyc")
    public void test_list_kyc(ITestContext context){

        Response response= kyc_module_helpers.get_KycList(BearerToken,PincodeToken,UserId,context);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("***Kyc List successfully retrieved and validated *****");
        } catch (AssertionError e) {
            logger.error("test_list_kyc failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }


    /**
     *Test case to test Get Kyc Template
     */
    @TestRails(id={"2390", "2391"})
    @Test(priority = 1,groups ={"regression","smoke","kyc"}, dependsOnMethods = "test_Create_User_Kyc")
    public void test_get_kyc_template(ITestContext context){


        Response response= kyc_module_helpers.GetKycTemplate(BearerToken,PincodeToken,UserId);

        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("*** Kyc Template successfully retrieved and validated ***");
        } catch (AssertionError e) {
            logger.error("test_get_kyc_template failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }

    /**
     *Test case to test Upload INVALID Kyc File_ID
     * BUG: ENG-3404
     * testcase disabled
     */
    @TestRails(id={"2613,2614","2615","2616","2617","2618"})
    @Test(enabled = false, priority = 2,groups ={"regression","smoke","kyc"},dataProvider = "InvalidKYCUploadData")
    public void test_upload_invalid_kyc_files(ITestContext context,Map<String, String> data){


        if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {

            throw new SkipException("Skipping KYC tests for Existing users");
        }

        String documentCategory = data.get("IDtype");
        String fileType = data.get("file");

        //File fileToUpload = getkycFileForCategory(documentCategory);
        File fileToUpload=  uploadkycfile(fileType);

        Response response= kyc_module_helpers.UploadKycFile(documentCategory,fileToUpload,BearerToken,PincodeToken,UserId,kyc_id,context);
        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();
        try {

            Assert.assertEquals(response.getStatusCode(),400);
            Assert.assertEquals(jsonPath.getString("details"), "File type is not supported", "Invalid KYC files should not be uploaded");

            logger.info("***" + documentCategory.toUpperCase() + "---invalid KYC files did not upload*******");

        } catch (AssertionError e) {
            logger.error(" test_upload_invalid_kyc_files failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }




    /**
     *Test case to test Upload Kyc File_ID
     */
    @TestRails(id={"2404","2405","2609","2610","2611","2612"})
    @Test(priority = 3,groups ={"regression","smoke","kyc"},dataProvider = "KYCUploadData")
    public void test_upload_kyc_Valid_files(ITestContext context,Map<String, String> data){


        if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {

            throw new SkipException("Skipping KYC tests for Existing users");
        }



        String documentCategory = data.get("IDtype");
        String fileformat = data.get("file");


        //File fileToUpload = getkycFileForCategory(documentCategory);
        File fileToUpload=  uploadkycfile(fileformat);

        Response response= kyc_module_helpers.UploadKycFile(documentCategory,fileToUpload,BearerToken,PincodeToken,UserId,kyc_id,context);

        try {

            Assert.assertEquals(response.getStatusCode(),202);
            logger.info("***" + documentCategory.toUpperCase() + "---KYC files successfully uploaded and validated*******");

        } catch (AssertionError e) {
            logger.error(" test_upload_kyc_files failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }

    }


    /**
     *Test case to test Update User Kyc on the V2 endpoint
     */
    /**
     * Test case to test Update User Kyc on the V2 endpoint
     * In Uganda, KYC is performed asynchronously.
     * To check if KYC is successful, call the /me endpoint and
     * look for kyc_status field set to SUCCESS. This can take from 1 second to 24 hours.
     */

    @TestRails(id = {""})
    @Test(enabled = false, priority = 4, groups = {"regression", "smoke", "kyc"}, dataProvider = "KYC_Update")
    public void test_update_user_kyc_with_duplicate_countryfields(ITestContext context, Map<String, String> data) throws FileNotFoundException, InterruptedException {

        if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {

            throw new SkipException("Skipping KYC tests for Existing users");
        }

        String submitValue = data.get("submit");

        // Generate request body **once** per test execution
        JSONObject requestBody;
        if (context.getAttribute("RequestBody_duplicate_country_fields") == null) {
            requestBody = GenerateKYC.generateRequestBody(country, kyc_id, UserId);

            // Modify the "location" field inside "address_details"
            try {
                JSONObject countryFields = requestBody.getJSONObject("country_fields");

                if ("GH".equalsIgnoreCase(country)) {

                    countryFields.put("ghana_card", "GHA-209994341-2"); // duplicate  country fields  for ghana

                } else if ("UG".equalsIgnoreCase(country)) {


                    countryFields.put("nin", "CM99083114L2EH"); // duplicate nin for Uganda
                    countryFields.put("uganda_id", "001120230"); // duplicate uganda_id for Uganda

                }
            } catch (JSONException e) {
                throw new RuntimeException("Failed to modify the location field in request body", e);
            }

            context.setAttribute("RequestBody_duplicate_country_fields", requestBody); // Store modified request body in the test context
        } else {
            requestBody = (JSONObject) context.getAttribute("RequestBody_duplicate_country_fields"); // Retrieve stored request body
        }

        // Use the pre-generated requestBody
        Response updateUserKYCResponse = kyc_module_helpers.UpdateUserKyc_V2(
                requestBody.toString(), submitValue, BearerToken, PincodeToken, UserId, kyc_id, context);

        // Call GetUserKyc and verify

        // Polling logic when submit is true
        if ("true".equalsIgnoreCase(submitValue)) {
            int maxAttempts = 20;
            int pollInterval = 1;
            int elapsedTime = 0;
            boolean kycVerified = false;
            Response confirmKYCverified = null;

            while (elapsedTime < maxAttempts) {
                confirmKYCverified = users_module_helpers.GetUserByJwt(BearerToken, PincodeToken,context);
                if (confirmKYCverified.getStatusCode() == 200) {
                    kycVerified = confirmKYCverified.jsonPath().getBoolean("kyc_verified");
                    if (kycVerified) {
                        break;
                    }
                }
                Thread.sleep(pollInterval * 1000);
                elapsedTime += pollInterval;
            }


            // Parse JSON response
            JsonPath jsonPath = confirmKYCverified.jsonPath();
            try {

                logger.info("KYC update blocked as expected due to duplicated identity");

                Assert.assertTrue(kycVerified,
                        "KYC verification did not succeed. Response: " + confirmKYCverified.getBody().asPrettyString());
                Assert.assertEquals(confirmKYCverified.getStatusCode(), 200);
                Assert.assertEquals(jsonPath.getString("status.status"), "BLOCKED", "User KYC status should be BLOCKED");
                Assert.assertEquals(jsonPath.getString("status.reason"), "DUPLICATED_IDENTITY", "Blocking reason should be DUPLICATED_IDENTITY");


            } catch (AssertionError e) {
                logger.error("test_update_user_kyc_with_duplicate_countryfields failed. Response: {}", confirmKYCverified.getBody().asPrettyString());
                throw e;
            }




        }


    }



    @TestRails(id = {""})
    @Test(enabled = false, priority = 4, groups = {"regression", "smoke", "kyc"}, dataProvider = "KYC_Update")
    public void test_update_user_kyc_with_invalid_locations(ITestContext context, Map<String, String> data) throws FileNotFoundException, InterruptedException {

        if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {
            throw new SkipException("Skipping KYC tests for Existing users");
        }

        String submitValue = data.get("submit");

        // Generate request body **once** per test execution
        JSONObject requestBody;
        if (context.getAttribute("sharedRequestBody_wronglocation") == null) {
            requestBody = GenerateKYC.generateRequestBody(country, kyc_id, UserId);

            // Modify the "location" field inside "address_details"
            try {
                JSONObject addressDetails = requestBody.getJSONObject("address_details");
                JSONObject countryFields = requestBody.getJSONObject("country_fields");

                if ("GH".equalsIgnoreCase(country)) {
                    addressDetails.put("location", "invalid union Municipal"); // Modify location for Ghana
                    addressDetails.put("location", ""); // Modify location for Ghana

                } else if ("UG".equalsIgnoreCase(country)) {
                    addressDetails.put("county", ""); // Modify county for Uganda
                    addressDetails.put("sub_county", ""); // Modify county for Uganda
                    addressDetails.put("district", ""); // Modify county for Uganda
                    addressDetails.put("village", ""); // Modify village for Uganda
                    addressDetails.put("parish", ""); // Modify parish for Uganda


                }
            } catch (JSONException e) {
                throw new RuntimeException("Failed to modify the location field in request body", e);
            }

            context.setAttribute("sharedRequestBody_wronglocation", requestBody); // Store modified request body in the test context
        } else {
            requestBody = (JSONObject) context.getAttribute("sharedRequestBody_wronglocation"); // Retrieve stored request body
        }

        // Use the pre-generated requestBody
        Response updateUserKYCResponse = kyc_module_helpers.UpdateUserKyc_V2(
                requestBody.toString(), submitValue, BearerToken, PincodeToken, UserId, kyc_id, context);

        // Call GetUserKyc and verify
        Response response = kyc_module_helpers.GetUserKyc(BearerToken, PincodeToken, UserId, kyc_id, context);

        // Polling logic when submit is true
        if ("true".equalsIgnoreCase(submitValue)) {
            int maxAttempts = 20;
            int pollInterval = 1;
            int elapsedTime = 0;
            boolean kycVerified = false;
            Response confirmKYCverified = null;

            while (elapsedTime < maxAttempts) {
                confirmKYCverified = users_module_helpers.GetUserByJwt(BearerToken, PincodeToken,context);
                if (confirmKYCverified.getStatusCode() == 200) {
                    kycVerified = confirmKYCverified.jsonPath().getBoolean("kyc_verified");
                    if (kycVerified) {
                        break;
                    }
                }
                Thread.sleep(pollInterval * 1000);
                elapsedTime += pollInterval;
            }

            Assert.assertTrue(kycVerified,
                    "KYC verification did not succeed. Response: " + confirmKYCverified.getBody().asPrettyString());

        }

        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();
        try {
            SoftAssert sa = new SoftAssert();
            Assert.assertEquals(response.getStatusCode(), 200);

            logger.info("**" + country.toUpperCase() + " --KYC successfully updated and validated when Submit is " + submitValue);

        } catch (AssertionError e) {
            logger.error("test_update_user_kyc_v2 failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }
    }

//schema validation suspended due to a bug in the update kyc response
    @TestRails(id = {"2675"})
    @Test(priority = 4,groups = {"regression","smoke"})
    public void test_validate_kyc_via_chenosis(ITestContext context) throws FileNotFoundException, InterruptedException {
        skipNonMtnUsers();
        Map<String, String>  submitValue = Map.of("submit", "false");
        //run update user kyc and make submit to false
        test_update_user_kyc_v2(context,submitValue);

        JSONObject requestBody;
        requestBody = (JSONObject) context.getAttribute("sharedRequestBody"); // Retrieve stored request body

        JSONObject personalDetails = requestBody.getJSONObject("personal_details");


        kyc_module_helpers.GetUserKyc(BearerToken,PincodeToken,UserId,kyc_id,context);
        String ghanaCard =(String) context.getSuite().getAttribute("national_id");

        String gender= faker.options().option("MALE", "FEMALE");
        String chenosisPhoneNumber = phoneNumber.substring(3);


        JSONObject chenosisRequestBody = new JSONObject();
        JSONObject chenosisdata = new JSONObject();

        chenosisdata.put("firstName", personalDetails.get("first_name"));
        chenosisdata.put("middleName", personalDetails.get("middle_name"));
        chenosisdata.put("lastName", personalDetails.get("last_name"));
        chenosisdata.put("dateOfBirth", personalDetails.get("date_of_birth"));
        chenosisdata.put("idNumber", ghanaCard);
        chenosisdata.put("phoneNumber", chenosisPhoneNumber);
        chenosisdata.put("alternativePhoneNumber", "");
        chenosisdata.put("registrationStatus", "active");
        chenosisdata.put("registrationDate", "2011-05-29T00:00:00.000Z");
        chenosisdata.put("residentialAddress", new JSONObject());
        chenosisdata.put("email", "");

        // Add to main payload
        chenosisRequestBody.put("statusCode", "0000");
        chenosisRequestBody.put("data", chenosisdata);
        chenosisRequestBody.put("transactionId", "rrt-0000000000000000000-x-xxx-0000000-0000000-0");

        Response chenosisResponse= kyc_module_helpers.getChenosis(UserId,gender,chenosisRequestBody.toString(),environment);
        Response response=null;
        if (chenosisResponse.getStatusCode() == 200)  {
            testARan = true;// this is to confirm that chenosis actually run successfulloy

            int maxAttempts = 100;
            int pollInterval = 1;
            int elapsedTime = 0;
            boolean kycVerified = false;
            Response confirmKYCverified = null;
// call the users me endpoint to verify if kyc verified is true
            while (elapsedTime < maxAttempts) {
                confirmKYCverified = users_module_helpers.GetUserByJwt(BearerToken, PincodeToken, context);
                if (confirmKYCverified.getStatusCode() == 200) {
                    kycVerified = confirmKYCverified.jsonPath().getBoolean("kyc_verified");
                    if (kycVerified) {
                        break;
                    }
                }
                Thread.sleep(pollInterval * 1000);
                elapsedTime += pollInterval;
                pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
            }


            // Call GetUserKyc and verify
             response = kyc_module_helpers.GetUserKyc(BearerToken, PincodeToken, UserId, kyc_id, context);
        }


        // Parse JSON response
        JsonPath jsonPath = response.jsonPath();


        try {
            Assert.assertEquals(jsonPath.getString("status"), "done", "User KYC status should be done");
            logger.info("*** get User Kyc data successfully validated  *******");
        } catch (AssertionError e) {
            logger.error("test_validate_kyc_via_chenosis failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }



    }

    @TestRails(id = {"2409", "2410", "2411", "2412", "2413", "2414", "2415"})
    @Description("Test case for creating user KYC with valid documents and information")
    @Test(priority = 5, groups = {"regression", "smoke"}, dataProvider = "KYC_Update")
    public void test_update_user_kyc_v2(ITestContext context, Map<String, String> data) throws FileNotFoundException, InterruptedException {
        if (testARan) {
            throw new SkipException("chenosis tests are running kyc, ignore this test");
        }
        if (!("L0".equals(LoanLevelToTest) || "wrib_BIZ".equals(LoanLevelToTest))) {
            throw new SkipException("Skipping KYC tests for Existing users");
        }

        String submitValue = data.get("submit");

        // Generate request body **once** per test execution
        JSONObject requestBody;
        if (context.getAttribute("sharedRequestBody") == null) {
            requestBody = GenerateKYC.generateRequestBody(country, kyc_id, UserId);
// If LoanLevelToTest is "wrib_BIZ", modify the names in personal_details using DataProvider
            if (LoanLevelToTest.equals("wrib_BIZ")) {
                JSONObject personalDetails = requestBody.getJSONObject("personal_details");
                
                // Get names from DataProvider for the current country
                Map<String, String> kycNames = DataProviders.getwribBizKycNamesForCountry(country);
                
                personalDetails.put("first_name", kycNames.get("first_name"));
                personalDetails.put("middle_name", kycNames.get("middle_name"));
                personalDetails.put("last_name", kycNames.get("last_name"));
                
                logger.info("*** Using wrib_BIZ KYC names for {}: {} {} {} ***", 
                    country.toUpperCase(),
                    kycNames.get("first_name"),
                    kycNames.get("middle_name"),
                    kycNames.get("last_name"));
            }
            context.setAttribute("sharedRequestBody", requestBody); // Store it in the test context
        } else {
            requestBody = (JSONObject) context.getAttribute("sharedRequestBody"); // Retrieve stored request body
        }

        // Use the pre-generated requestBody
        Response updateUserKYCResponse = kyc_module_helpers.UpdateUserKyc_V2(
                requestBody.toString(), submitValue, BearerToken, PincodeToken, UserId, kyc_id, context);


        // Polling logic when submit is true
        if ("true".equalsIgnoreCase(submitValue)) {
            int maxAttempts = 100;
            int pollInterval = 1;
            int elapsedTime = 0;
            boolean kycVerified = false;
            Response confirmKYCverified = null;
// call the users me endpoint to verify if kyc verified is true
            while (elapsedTime < maxAttempts) {
                confirmKYCverified = users_module_helpers.GetUserByJwt(BearerToken, PincodeToken,context);
                if (confirmKYCverified.getStatusCode() == 200) {
                    kycVerified = confirmKYCverified.jsonPath().getBoolean("kyc_verified");
                    if (kycVerified) {
                        break;
                    }
                }
                Thread.sleep(pollInterval * 1000);
                elapsedTime += pollInterval;
                pollInterval = Math.min(pollInterval * 2, 10); // Exponential backoff with a cap
            }


            // Call GetUserKyc and verify
            Response response = kyc_module_helpers.GetUserKyc(BearerToken, PincodeToken, UserId, kyc_id, context);

            // Parse JSON response
            JsonPath jsonPath = response.jsonPath();
            try {
                logger.info("**" + country.toUpperCase() + " --KYC successfully updated and validated when Submit is " + submitValue);

                SoftAssert sa = new SoftAssert();
                Assert.assertEquals(updateUserKYCResponse.getStatusCode(), 200);
                sa.assertEquals(jsonPath.getString("personal_details.date_of_birth"),
                        requestBody.getJSONObject("personal_details").getString("date_of_birth"));
                sa.assertEquals(jsonPath.getString("user_id"), UserId);
                sa.assertEquals(jsonPath.getString("country"), country.toUpperCase());
                sa.assertEquals(jsonPath.getString("id"), kyc_id);

                if (country.equalsIgnoreCase("gh")) {
                    sa.assertEquals(jsonPath.getString("address_details.address_line_1"),
                            requestBody.getJSONObject("address_details").getString("street"));
                    sa.assertEquals(jsonPath.getString("country_fields.ghana_card"),
                            requestBody.getJSONObject("country_fields").getString("ghana_card"));
                    sa.assertEquals(jsonPath.getString("address_details.city"),
                            requestBody.getJSONObject("address_details").getString("location"));
                } else if (country.equalsIgnoreCase("ug")) {
                    sa.assertEquals(jsonPath.getString("full_address_details.district"),
                            requestBody.getJSONObject("address_details").getString("district"));
                    sa.assertEquals(jsonPath.getString("country_fields.nin"),
                            requestBody.getJSONObject("country_fields").getString("nin"));
                    sa.assertEquals(jsonPath.getString("full_address_details.county"),
                            requestBody.getJSONObject("address_details").getString("county"));
                    sa.assertEquals(jsonPath.getString("country_fields.uganda_id"),
                            requestBody.getJSONObject("country_fields").getString("uganda_id"));
                }

               else if (country.equalsIgnoreCase("zm")) {
                    sa.assertEquals(jsonPath.getString("address_details.address_line_1"),
                            requestBody.getJSONObject("address_details").getString("street"));
                    sa.assertEquals(jsonPath.getString("country_fields.national_id"),
                            requestBody.getJSONObject("country_fields").getString("national_id"));
                  //  sa.assertEquals(jsonPath.getString("address_details.city"),
                          //  requestBody.getJSONObject("address_details").getString("location"));
                }
                sa.assertAll();
                // File upload checks
                Assert.assertTrue(jsonPath.getBoolean("files.ID.uploaded"));
                Assert.assertTrue(jsonPath.getBoolean("files.SELFIE.uploaded"));
                Assert.assertTrue(jsonPath.getBoolean("files.ID_FRONT.uploaded"));
                Assert.assertTrue(jsonPath.getBoolean("files.ID_BACK.uploaded"));

//verify kyc status

                Assert.assertEquals(jsonPath.getString("status"), "done", "User KYC status should be done");

                // Schema validation
                String schemaPath = "updateUserKycV2_Schema_" + country.toUpperCase() + ".json";
               updateUserKYCResponse.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath(schemaPath));


            } catch (AssertionError e) {

                Assert.assertTrue(kycVerified,
                        "KYC verification did not succeed. Response: " + confirmKYCverified.getBody().asPrettyString());
                throw e;
            }


        }

    }

    /**
     *Test case to test Get User Kyc
     */
    @TestRails(id={"2402","2403"})
    @Test(priority = 6,groups ={"regression","smoke","kyc"},description="this test depends on Create User Kyc")
    public void test_get_user_kyc(ITestContext context){
        logger.info("*** getting user   Kyc  *******");
        Response response= kyc_module_helpers.GetUserKyc(BearerToken,PincodeToken,UserId,kyc_id,context);


        try {

            Assert.assertEquals(response.getStatusCode(),200);

            logger.info("*** get User Kyc data successfully validated *******");
        } catch (AssertionError e) {
            logger.error("test_get_user_kyc failed. Response: {}", response.getBody().asPrettyString());
            throw e;
        }


    }


}
