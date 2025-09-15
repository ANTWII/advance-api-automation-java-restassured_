package helpers.UserManagement_Helpers;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.ITestContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class payment_method_module_helpers {
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Payment method Endpoints
     * ****************************************************************
     */

    /**
     * this method will handle list payment method  test cases
     */

    public static Response ListPaymentMethods(String bearerToken, String pincodeToken, String userId,ITestContext context){
        String get_ListPaymentMethods=   getURL().getString("get_ListPaymentMethods");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .get(get_ListPaymentMethods);



        // Parse the response and filter IDs where "default" is false
      //  List<String> paymentMethodIDs = new ArrayList<>();
        JsonPath jsonPath = response.getBody().jsonPath();
        List<Map<String, Object>> paymentMethods = jsonPath.getList("$");

        for (Map<String, Object> paymentMethod : paymentMethods) {
            Boolean isDefault = (Boolean) paymentMethod.get("default");
            if (isDefault != null && isDefault) {
               // paymentMethodIDs.add((String) paymentMethod.get("id"));
                context.getSuite().setAttribute("payment_method_id", paymentMethod.get("id"));
            }
        }




        return response;
    }

    public static Response CreateUserPaymentMethod(String Payload, String bearerToken, String pincodeToken, String userId,ITestContext context){
        String post_CreateUserPaymentMethod=   getURL().getString("post_CreateUserPaymentMethod");


        Response response=
                given()
                        .contentType("application/json")
                        .body(Payload)
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .when()
                        .post(post_CreateUserPaymentMethod);


//setting payment_method_id as a global Variable
        String payment_method_id = response.jsonPath().get("id");
        Boolean isDefault = (Boolean) response.jsonPath().get("default");

        if (payment_method_id != null && isDefault != null && isDefault) {
            System.out.println("Setting payment_method_id: " + payment_method_id);
            context.getSuite().setAttribute("payment_method_id",payment_method_id);
        }


        return response;
    }

    public static Response GetPaymentMethodById(String bearerToken,String pincodeToken,String userId,String payment_method_id){
        String get_GetPaymentMethodById=   getURL().getString("get_GetPaymentMethodById");


        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("payment_method_id",payment_method_id)
                        .when()
                        .get(get_GetPaymentMethodById);

        return response;
    }

    public static Response UpdatePaymentMethod(String Payload,String bearerToken,String pincodeToken,String userId,String payment_method_id){
        String put_UpdatePaymentMethod=   getURL().getString("put_UpdatePaymentMethod");


        Response response=
                given()
                        .contentType("application/json")
                        .body(Payload)
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("payment_method_id",payment_method_id)
                        .when()
                        .put(put_UpdatePaymentMethod);

        return response;
    }

    /**
     * this method will handle Delete payment method  test cases
     */

    public static Response RemovePaymentMethodById(String bearerToken,String pincodeToken,String userId,String payment_method_id){
        String delete_RemovePaymentMethodById=   getURL().getString("delete_RemovePaymentMethodById");


        Response response=
                given()
                        .contentType("application/json")
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)
                        .pathParam("user_id",userId)
                        .pathParam("payment_method_id",payment_method_id)
                        .when()
                        .delete(delete_RemovePaymentMethodById);

        return response;
    }
}
