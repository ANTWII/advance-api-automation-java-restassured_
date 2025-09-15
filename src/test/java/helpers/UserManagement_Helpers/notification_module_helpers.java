package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;
import payload.notifications_Payload;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class notification_module_helpers {

    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }
    /*
     * this is the beginning of Methods created for Notifications Endpoints
     * ****************************************************************
     */
    /**
     * this method will handle Validate Pincode test cases
     */
    public static Response UpdateNotifications(notifications_Payload Payload, String bearerToken, String pincodeToken, String userId, ITestContext context){
        String put_UpdateNotificationToken=   getURL().getString("put_UpdateNotificationToken");

        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .contentType("application/json")
                        .body(Payload)
                        .when()
                        .put(put_UpdateNotificationToken);

//setting device ID as a global Variable
        String deviceID=Payload.getDevice_id();
        if (deviceID != null) {
            System.out.println("Setting deviceID: " + deviceID);
            context.getSuite().setAttribute("device-id",deviceID);
        }
        //setting kochava_id as a global Variable
        String kochava_id=Payload.getKochava_id();
        if (kochava_id != null) {
            System.out.println("Setting kochava_id: " + kochava_id);
            context.getSuite().setAttribute("kochava_id",kochava_id);
        }
        //setting appsflyer as a global Variable
        String appsflyer=Payload.getAppsflyer_id();
        if (appsflyer != null) {
            System.out.println("Setting appsflyer: " + appsflyer);
            context.getSuite().setAttribute("appsflyer",appsflyer);
        }
        return response;
    }




}
