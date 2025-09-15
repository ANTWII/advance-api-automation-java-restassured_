package helpers.UserManagement_Helpers;

import io.restassured.response.Response;
import org.testng.ITestContext;

import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static io.restassured.RestAssured.given;

public class questions_modules_helpers {
    /**
     *create variables to set global variables required for this user management  moddule
     */
    private  static String  selectedQuestionID;
    private   static String selectedQuestion;
    /**
     *Method created for getting URL's from properties file
     */
    static ResourceBundle getURL(){

        ResourceBundle routes=ResourceBundle.getBundle("UserManagementApi");//Load Properties file
        return routes;
    }

    /*
     * this is the beginning of Methods created for Questions Endpoints
     * ****************************************************************
     */

    /**
     * this method will handle Get Questions  test cases
     */
    public static Response GetQuestions(ITestContext context){
        String get_GetQuestions=   getURL().getString("get_GetQuestions");

        Response response=
                given()
                        .when()
                        .get(get_GetQuestions);

        //return the response body in a list
        List<Map<String, String>> array = response.jsonPath().getList("");

        // Generate a random index
        int randomIndex = (int) (Math.random() * array.size());
/*
        for (Map<String, String> item : array) {
            String id = item.get("id");
            String rawQuestion = item.get("raw_question");

        }

 */
        // Select a random item from the array
        Map<String, String> selectedItem = array.get(randomIndex);


        // Save the selected item's id and raw_question and Answer in global variables
        selectedQuestionID = selectedItem.get("id");
        selectedQuestion = selectedItem.get("raw_question");


        if (selectedQuestionID != null) {
            System.out.println("Setting selected Answer ID: " + selectedQuestionID);
            context.getSuite().setAttribute("selectedQuestionID",selectedQuestionID);
        }

        if (selectedQuestion != null) {
            System.out.println("Setting selected Question: " + selectedQuestion);
            context.getSuite().setAttribute("selectedQuestion",selectedQuestion);
        }

        return response;
    }
}
