package utilities;

import com.github.javafaker.Faker;
import org.json.JSONArray;
import org.json.JSONObject;
import payload.CreateSurveyV2_Payload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static utilities.GenerateSalaryDate.getNextSalaryDateAsTimestampString;

public class CreateSurvey {






    public  static CreateSurveyV2_Payload createSurveyPayload(String questionId, int duration, Object answer, String type) {
        CreateSurveyV2_Payload survey = new CreateSurveyV2_Payload();
        survey.setType("com.wribcredit.data.remote.model.survey." + type);
        survey.setQuestion_id(questionId);
        survey.setDuration(duration);
        if (type.equals("NetworkSurveyTextAnswer") || type.equals("NetworkSurveyContactAnswer")|| type.equals("NetworkSurveyAddressAnswer")) {
            survey.setAnswer( answer);
        } else {
            survey.setAnswer_id((String) answer);
        }
        return survey;
    }

    public  static CreateSurveyV2_Payload createSurveyPayload(String questionId, int duration, String fullName, String phoneNumber, String type) {
        CreateSurveyV2_Payload survey = new CreateSurveyV2_Payload();
        survey.setType("com.wribcredit.data.remote.model.survey." + type);
        survey.setQuestion_id(questionId);
        survey.setDuration(duration);
        survey.setFull_name(fullName);
        survey.setPhone_number(phoneNumber);
        return survey;
    }






    /*
   Not  Required for survey
    1.  id: '206'
    2.  id: '207'
    3.  id: '101'
     */
    //kyc survey

    public static List<CreateSurveyV2_Payload> generate_kyc_Survey(String phone_1, String phone_2, String country, Faker faker) {
        List<CreateSurveyV2_Payload> surveys = new ArrayList<>(List.of(
                createSurveyPayload("101", 22, faker.internet().emailAddress(), "NetworkSurveyTextAnswer"),
                createSurveyPayload("102", 19, faker.name().fullName().replaceAll("[^a-zA-Z\\s]", ""),phone_1, "NetworkSurveyContactAnswer"),
                createSurveyPayload("103", 30, String.valueOf(faker.number().numberBetween(1, 4)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("104", 32, String.valueOf(faker.number().numberBetween(1, 3)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("105", 33, String.valueOf(faker.number().numberBetween(1, 6)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("106", 35, String.valueOf(faker.number().numberBetween(1, 4)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("107", 36, String.valueOf(faker.number().numberBetween(1, 6)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("109", 8, String.valueOf(faker.number().numberBetween(1, 4)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("110", 34, String.valueOf(faker.number().numberBetween(1, 8)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("201", 38, String.valueOf(faker.number().numberBetween(1, 6)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("202", 39, String.valueOf(faker.number().numberBetween(1, 5)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("203", 4, String.valueOf(faker.number().numberBetween(1, 30)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("204", 6, faker.job().title(), "NetworkSurveyTextAnswer"),
                createSurveyPayload("205", 3, String.valueOf(faker.number().numberBetween(1, 6)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("206", 10, faker.job().title(), "NetworkSurveyTextAnswer"),
               // createSurveyPayload("207", 5, String.valueOf(faker.number().numberBetween(1, 3)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("207", 5, String.valueOf((2)), "NetworkSurveyRadioAnswer"),

                createSurveyPayload("208", 7, String.valueOf(faker.number().numberBetween(1, 3)), "NetworkSurveyRadioAnswer"),

                createSurveyPayload("301", 11, faker.name().fullName().replaceAll("[^a-zA-Z\\s]", ""), phone_2, "NetworkSurveyContactAnswer"),
                createSurveyPayload("302", 22, String.valueOf(faker.number().numberBetween(1, 6)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("303", 24, String.valueOf(faker.number().numberBetween(1, 8)), "NetworkSurveyRadioAnswer")
        ));

        if ("gh".equalsIgnoreCase(country)) {
            surveys.add(createSurveyPayload("108", 37, String.valueOf(faker.number().numberBetween(1, 2)), "NetworkSurveyRadioAnswer"));
        }

        if ("zm".equalsIgnoreCase(country)) {
            // Use Iterator to remove elements safely
            surveys.removeIf(s -> s.getQuestion_id().equals("207") || s.getQuestion_id().equals("208") || s.getQuestion_id().equals("301") || s.getQuestion_id().equals("302")||s.getQuestion_id().equals("110"));

            // Add the specific entry for Zambia
            String salaryDateMillis = getNextSalaryDateAsTimestampString();

            surveys.add(createSurveyPayload("209", 5, salaryDateMillis, "NetworkSurveyTextAnswer"));
            surveys.add(createSurveyPayload("111", 5, String.valueOf(faker.number().numberBetween(1, 2)), "NetworkSurveyRadioAnswer"));
            surveys.add(createSurveyPayload("112", 5, String.valueOf(faker.number().numberBetween(1, 2)), "NetworkSurveyRadioAnswer"));

        }
        return surveys;
    }

//kyb survey
    public static List<CreateSurveyV2_Payload>  generate_kyb_Survey(String phone_1,String country) {
        Faker faker = new Faker();

        List<CreateSurveyV2_Payload> kybsurveys = new ArrayList<>(List.of(
                // Business Information Section
                createSurveyPayload("1002", 30, faker.company().name(), "NetworkSurveyTextAnswer"),
                createSurveyPayload("1003", 30, faker.company().industry(), "NetworkSurveyTextAnswer"),
                createSurveyPayload("1005", 33, getAddress( country), "NetworkSurveyAddressAnswer"),

                // Financial Section
                createSurveyPayload("1006", 20, String.valueOf(faker.number().numberBetween(1, 5)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("1007", 20, String.valueOf(faker.number().numberBetween(1, 5)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("1010", 20, String.valueOf(faker.number().numberBetween(1, 4)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("1011", 20, String.valueOf(faker.number().numberBetween(1, 3)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("1012", 20,String.valueOf(faker.number().numberBetween(1, 6)) , "NetworkSurveyRadioAnswer"),

                // Reference Section
               createSurveyPayload("1013", 11, faker.name().fullName().replaceAll("[^a-zA-Z\\s]", ""), phone_1, "NetworkSurveyContactAnswer"),

               createSurveyPayload("1014", 25, String.valueOf(faker.number().numberBetween(1, 6)), "NetworkSurveyRadioAnswer"),
                createSurveyPayload("1015", 26, String.valueOf(faker.number().numberBetween(1, 2)), "NetworkSurveyRadioAnswer")

        ));

        return kybsurveys;
    }




    public static JSONArray createSurveyJsonArray(List<CreateSurveyV2_Payload> surveys) {
        JSONArray jsonArray = new JSONArray();
        for (CreateSurveyV2_Payload survey : surveys) {
            jsonArray.put(new JSONObject(survey));
        }
        return jsonArray;
    }
    //method to filter out question ids
    public static List<CreateSurveyV2_Payload> filterSurveyPayloadsByQuestionIds(
            List<CreateSurveyV2_Payload> surveys, List<String> questionIdsToRemove) {
        return surveys.stream()
                .filter(survey -> !questionIdsToRemove.contains(survey.getQuestion_id()))
                .collect(Collectors.toList());
    }



    private   static Map<String, Object> getAddress(String country) {
        Map<String, Object> GHaddressAnswer = new HashMap<>();
        GHaddressAnswer.put("region", "Greater Accra Region");
        GHaddressAnswer.put("location", "Adenta Municipal");
        GHaddressAnswer.put("street", "Adoma street");

        Map<String, Object> ZMaddressAnswer = new HashMap<>();
        GHaddressAnswer.put("province", "Eastern");
        GHaddressAnswer.put("district", "Chipangali District");
        GHaddressAnswer.put("street", "kukuma street");

        Map<String, Object> UGaddressAnswer = new HashMap<>();
        UGaddressAnswer.put("district", "KAMPALA");
        UGaddressAnswer.put("county", "KAWEMPE DIVISION NORTH");
        UGaddressAnswer.put("sub_county", "KAWEMPE DIVISION");
        UGaddressAnswer.put("parish", "KAZO-ANGOLA");
        UGaddressAnswer.put("village", "LUGOBA");
        UGaddressAnswer.put("street", "LUGOBA JULLO");
        UGaddressAnswer.put("building", "GOBAB");
        UGaddressAnswer.put("floor", "LIGOB");
        UGaddressAnswer.put("room", "SECOND");

        if ("gh".equalsIgnoreCase(country)) {
            return GHaddressAnswer;
        } else if ("ug".equalsIgnoreCase(country)) {
            return UGaddressAnswer;
        }
          else if ("zm".equalsIgnoreCase(country)) {
              return ZMaddressAnswer;
            }

          else {
            return new HashMap<>(); // Return empty map for unsupported country
        }
    }


}
