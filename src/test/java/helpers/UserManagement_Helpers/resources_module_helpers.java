package helpers.UserManagement_Helpers;

import io.restassured.response.Response;

import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class resources_module_helpers {
    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }
    /*
     * this is the beginning of Methods created for resources Endpoints
     * ************************************************************
     */

    /**
     * this method will handle all get payment method types  test cases
     */
    public static Response GetPaymentMethodTypes(String bearerToken,String pincodeToken){

        String GetPaymentMethodTypes= getURL().getString("get_GetPaymentMethodTypes");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)
                        .header("pincode-token",  pincodeToken)


                        .when()
                        .get(GetPaymentMethodTypes);
        return response;
    }

    /**
     * this method will handle all get database url  test cases
     */
    public static Response get_GetDataBaseUrl(String bearerToken){

        String get_GetDataBaseUrl= getURL().getString("get_GetDataBaseUrl");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)


                        .when()
                        .get(get_GetDataBaseUrl);
        return response;
    }

    /**
     * this method will handle all List Address tree  test cases
     */
    public static Response get_GetAddressTree(String bearerToken){

        String get_GetAddressTree= getURL().getString("get_GetAddressTree");
        Response response=
                given()
                        .header("Authorization", "Bearer " + bearerToken)


                        .when()
                        .get(get_GetAddressTree);
        return response;
    }
}
