package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;
import payload.DataCollection_Payload;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class data_collection_module_helpers {


    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Data collection Endpoints
     * ************************************************************
     */

    /**
     * this method will handle the Update  Data Collections  test cases
     */


    public static Response UpdateDataCollection(DataCollection_Payload Payload, String bearerToken, String pincodeToken, String userId, ITestContext context){
        String post_UpdateDataCollection=   getURL().getString("post_UpdateDataCollection");


        Response response=
                given()
                        .contentType("application/json")
                        .body(Payload)
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .post(post_UpdateDataCollection);

        //setting Session ID as a global Variable
        String session_id=Payload.getSession_id();
        if (session_id != null) {
            System.out.println("Setting session_id: " + session_id);
            context.getSuite().setAttribute("session_id",session_id);
        }

        //setting device_platform as a global Variable
        String device_platform=Payload.getDevice_platform();
        if (device_platform != null) {
            System.out.println("Setting device_platform: " + device_platform);
            context.getSuite().setAttribute("device_platform",device_platform);
        }



        return response;
    }




}
