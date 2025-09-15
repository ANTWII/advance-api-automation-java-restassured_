package helpers.UserManagement_Helpers;

import io.restassured.RestAssured;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.ITestContext;
import payload.USSD_Payload;
import utilities.credentialsUtility;

import java.util.Map;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class ussd_module_helpers {

    /**
     *create variables to set global variables required for this user management  moddule
     */
    private static   String BearerToken;
    private static   String PincodeToken;
    private static   String UserId;
    private static String   otp;



    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }
    /*
     * this is the beginning of Methods created for USSD Endpoints
     * ************************************************************
     */

    /**
     * this method will handle all get login status test cases
     */
    public static Response GetLoginStatus(String queryphone,String apiKey, ITestContext context){

        String get_GetLoginStatus= getURL().getString("get_GetLoginStatus");

        Response response=
                given()
                        .header("x-api-key",apiKey)
                        .pathParam("phone_number",queryphone)
                        .when()
                        .get(get_GetLoginStatus);
        return response;
    }
    /**
     * this method will handle all Validate pincode on ussd  test cases
     */
    public static Response ValidatePinCode_USSD(USSD_Payload Payload,String apiKey, ITestContext context){
        String post_ValidatePinCode_USSD=   getURL().getString("post_ValidatePinCode_USSD");

        Response response=
                given()
                        .contentType("application/json")
                        .header("x-api-key",apiKey)
                        .body(Payload)
                        .pathParams("phone_number",Payload.getPhone_number(),"pincode",Payload.getPincode())
                        .when()
                        .post(post_ValidatePinCode_USSD);



        Headers headers = response.getHeaders();
        for (io.restassured.http.Header header : headers) {
            if (header.getName().equalsIgnoreCase("pincode-token")) {
                PincodeToken = header.getValue();
            }
            if (header.getName().equalsIgnoreCase("auth-token")) {
                BearerToken = header.getValue();
            }
        }
        // Set Pincode token global variables
        if (PincodeToken != null) {
            System.out.println("Setting pincodeToken: " + PincodeToken);
            context.getSuite().setAttribute("pincode-token",PincodeToken);
        }

        // Set new Bearer token global variables
        if (BearerToken != null) {
            System.out.println("Setting new Bearer  token Value : " + BearerToken);
            context.getSuite().setAttribute("BearerToken",BearerToken);
        }

        UserId = response.jsonPath().get("user_data.id");
        if (UserId != null){
            System.out.println("Setting UserID: " + UserId);
            context.getSuite().setAttribute("user_id",UserId);
        }



        return response;
    }
    /**
     * this method will handle all ussd login from external test cases
     */
    public static Response UssdLoginExternal(USSD_Payload Payload, String bearerToken,String apiKey,ITestContext context){
        String post_ExternalUSSDLogin=   getURL().getString("post_ExternalUSSDLogin");

        String phone_number=Payload.getPhone_number();
        String pincode=Payload.getPincode();
        String national_id=Payload.getNational_id();

        Map<String,String> ussdLoginFromExternal= Map.of("phone_number",phone_number,"pincode",pincode,"national_id",national_id);
        Response response=
                given()
                        .contentType("application/json")
                        .accept("application/json")
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("x-api-key",apiKey)
                        .queryParams(ussdLoginFromExternal)
                        .body(Payload)
                        .when()
                        .post(post_ExternalUSSDLogin);
        return response;
    }

    /**
     * this method will handle generate OTP on the ussd test cases
     */
    public static Response GenerateOtp(JSONObject Payload,String apiKey, ITestContext context){
        String post_GenerateOtp=   getURL().getString("post_GenerateOTP");

        Response response=
                given()
                        .contentType("application/json")
                        .header("x-api-key",apiKey)
                        .body(Payload.toString())
                        .when()
                        .post(post_GenerateOtp)
                        .prettyPeek();

        //setting OTP as a global Variable
        otp = response.jsonPath().get("otp");

        if (otp != null) {
            System.out.println("Setting OTP: " + otp);
            context.getSuite().setAttribute("otp",otp);
        }


        return response;
    }

}
