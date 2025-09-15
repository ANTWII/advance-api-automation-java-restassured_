package helpers.Topup_Helpers;

import io.restassured.response.Response;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class topup_type_helpers {

    /**
     *create variables to set global variables required for this Top Up  moddule
     */


    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("TopupApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Get Topup Details Endpoints
     * ************************************************************
     */

    /**
     * this method will handle get Topup Type from details   test cases
     */
    public static Response GetTopUpDetails(String topup_type, String bearerToken, String pincodeToken, String userId){
        String get_GetTopUpDetails=   getURL().getString("get_GetTopUpDetails");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("topup_type",topup_type )
                        .contentType("application/json")
                        .when()
                        .get(get_GetTopUpDetails);
        return response;
    }
}
