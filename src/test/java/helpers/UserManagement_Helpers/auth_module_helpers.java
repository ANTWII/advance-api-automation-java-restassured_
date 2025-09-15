package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;
import payload.Pincode_Payload;

import java.io.File;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class auth_module_helpers {
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Authentication-PinCode Endpoints
     * ****************************************************************
     */

    /**
     * this method will handle Validate Pincode test cases
     */
    public static Response ValidatePincode(Pincode_Payload Payload, String bearerToken){
        String post_ValidatePincode=   getURL().getString("post_ValidatePincode");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .contentType("application/json")
                        .body(Payload)
                        .when()
                        .post(post_ValidatePincode);


        return response;
    }



    /**
     * this method will handle reset Pincode test cases
     */

    public static Response pincodeReset(String bearerToken,String platform){
        String post_PincodeReset=   getURL().getString("post_PincodeReset");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("app-platform", platform)
                        .contentType("application/json")
                        .when()
                        .post(post_PincodeReset);


        return response;
    }

    /**
     * this method will handle reset Pincode test cases
     */

    public static Response createResetlink(String bearerToken,String platform){
        String post_CreateResetLinkDetails=   getURL().getString("post_CreateResetLinkDetails");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("app-platform", platform)
                        .contentType("application/json")
                        .when()
                        .post(post_CreateResetLinkDetails);


        return response;
    }

    /**
     * this method will handle liviliness validationfor  Pincode test cases
     */

    public static Response ValidateUserIdentityResetPincode(File fileToUpload,String bearerToken, String platform, String issuer, String national_id, String country,ITestContext context){
        String post_ValidateUserIdentityResetPincode=   getURL().getString("post_ValidateUserIdentityResetPincode");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("app-platform", platform)
                        .queryParam("issuer",issuer)
                        .queryParam("national_id",national_id)
                        .queryParam("country",country.toUpperCase())
                        .multiPart("selfie_image", fileToUpload, "multipart/form-data")
                        .when()
                        .post(post_ValidateUserIdentityResetPincode);
        String  reset_token = response.jsonPath().get("reset_token");
        if (reset_token != null){

            System.out.println("Setting Reset Token: " + reset_token);
            context.getSuite().setAttribute("reset_token",reset_token);
        }

        return response;
    }



    /**
     * this method will handle Update  Pincode test cases
     */
    public static Response UpdatePincode(Pincode_Payload Payload, String bearerToken, ITestContext context){
        String put_UpdatePincode=   getURL().getString("put_UpdatePincode");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .contentType("application/json")
                        .body(Payload)
                        .when()
                        .put(put_UpdatePincode);

        return response;
    }

}



