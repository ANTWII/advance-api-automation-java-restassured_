package helpers.UserManagement_Helpers;

import io.restassured.http.Headers;
import io.restassured.response.Response;
import org.testng.ITestContext;
import payload.Pincode_Payload;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class change_pin_code_module_helpers {

    private static   String PincodeToken;


    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Change Pin code  Endpoints
     * ****************************************************************
     */


    /**
     * this method will handle Validate change Pincode test cases
     */
    public static Response ValidateChangePincode(Pincode_Payload Payload, String userId, String pincodeToken, String bearerToken, ITestContext context){
        String post_ValidateChangePincode=   getURL().getString("post_ValidateChangePincode");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("user_id",userId)
                        .body(Payload)
                        .when()
                        .post(post_ValidateChangePincode);

      String  reset_token = response.jsonPath().get("reset_token");
        if (reset_token != null){

            System.out.println("Setting Reset Token: " + reset_token);
            context.getSuite().setAttribute("reset_token",reset_token);
        }


        return response;
    }


    /**
     * this method will handle Set change Pincode test cases
     */
    public static Response SetChangePincode(Pincode_Payload Payload, String userId, String pincodeToken, String bearerToken, ITestContext context){
        String put_SetChangePincode=   getURL().getString("put_SetChangePincode");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .contentType("application/json")
                        .pathParam("user_id",userId)
                        .body(Payload)
                        .when()
                        .put(put_SetChangePincode);


        // Retrieve the pincode-token header
         pincodeToken = response.getHeader("pincode-token");

// Check if the header is present and set it as a global variable
        if (pincodeToken != null) {
            System.out.println("Setting pincodeToken: " + pincodeToken);
            context.getSuite().setAttribute("pincode-token", pincodeToken);
        } else {
            System.out.println("pincode-token header not found in the response.");
        }


        return response;
    }

}
