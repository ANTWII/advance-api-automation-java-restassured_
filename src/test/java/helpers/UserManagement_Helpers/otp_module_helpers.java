package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;
import payload.Otp_Payload;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;
import static utilities.GenerateBearerToken.generateBearerToken;

public class otp_module_helpers {
    /**
     *create variables to set global variables required for this user management  moddule
     */
    private static   String BearerToken;
    private  static String  phonenumber;


    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }
    /*
     * this is the beginning of Methods created for OTP Endpoints
     * ****************************************************************
     */

    /**
     * this method will handle Send Otp test cases
     */
    public static Response SendOtp(Otp_Payload Payload,ITestContext context){
        String post_SendOtp=   getURL().getString("post_SendOtp");

        Response response=
                given()
                        .contentType("application/json")
                        .body(Payload)
                        .when()
                        .post(post_SendOtp);
        //setting Phone number  as a global Variable
        phonenumber = Payload.getPhone_number();

        if (phonenumber != null) {
            System.out.println("Setting phonenumber: " + phonenumber);
            context.getSuite().setAttribute("phonenumber",phonenumber);
        }


        return response;
    }
    /**
     * this method will handle Verify  Otp test cases
     */
    public static Response VerifyOtp(Otp_Payload  Payload, ITestContext context){
        String post_VerifyOtp=   getURL().getString("post_VerifyOtp");
        String environment=(String) context.getSuite().getAttribute("environment");
        Response response=
                given()
                        .contentType("application/json")
                        .body(Payload)
                        .when()
                        .post(post_VerifyOtp);
        //setting refresh token  as a global Variable
        BearerToken = response.jsonPath().get("token");
        //BearerToken=generateBearerToken(BearerToken,environment);
        //setting Bearer token  as a global Variable
        if (BearerToken != null) {
            BearerToken=generateBearerToken(BearerToken,environment);
            System.out.println("Setting Bearer token: " + BearerToken);
            context.getSuite().setAttribute("BearerToken",BearerToken);
        }
        return response;
    }

}
