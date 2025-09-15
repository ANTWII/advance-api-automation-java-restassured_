package utilities;
import com.github.javafaker.Faker;
import  org.json.JSONObject;
import org.json.JSONTokener;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

import java.io.File;

import static utilities.GenerateID.generatedNationID;
import static utilities.GenerateRandomLocations.getRandomRegionWithLocation;

public class GenerateKYC {

    private final   Faker faker = new Faker();



    public static JSONObject generateRequestBody(String country, String kyc_id, String userId) throws FileNotFoundException {
        Faker faker = new Faker();
        Date birthday = faker.date().birthday(18, 65);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = sdf.format(birthday);
        String street = faker.address().streetAddress();
        String firstName = faker.name().firstName();
        String middleName = faker.name().firstName();
        String lastName = faker.name().lastName();
        String gender = faker.demographic().sex().toUpperCase();
        String nationIDCard = generatedNationID(country);

      //  String filePath = "src/test/java/payload/updateUserkyc_v2_" + country + ".json";
        String filePath = String.format("src/test/java/payload/%s_kyc.json", country.toLowerCase());

        FileReader fileReader = new FileReader(new File(filePath));
        JSONObject requestBody = new JSONObject(new JSONTokener(fileReader));

        requestBody.put("id", kyc_id);
        requestBody.put("user_id", userId);
        requestBody.put("country", country.toUpperCase());

        JSONObject addressDetails = requestBody.getJSONObject("address_details");
        JSONObject personalDetails = requestBody.getJSONObject("personal_details");
        JSONObject countryFields = requestBody.getJSONObject("country_fields");

        // Populate country-specific fields
        if (country.equalsIgnoreCase("gh")) {
            populateGhanaAddressDetails(addressDetails, countryFields, nationIDCard);
        } else if (country.equalsIgnoreCase("ug")) {
            populateUgandaAddressDetails(faker, addressDetails, countryFields, nationIDCard);
        } else if (country.equalsIgnoreCase("zm")) {
            populateZambiaAddressDetails(addressDetails, countryFields, nationIDCard);
        }

        addressDetails.put("street", street);
        personalDetails.put("first_name", firstName);
        personalDetails.put("middle_name", middleName);
        personalDetails.put("last_name", lastName);
        personalDetails.put("gender", gender);
        personalDetails.put("date_of_birth", formattedDate);

        return requestBody;
    }

    private static void populateGhanaAddressDetails(JSONObject addressDetails, JSONObject countryFields, String nationIDCard) throws FileNotFoundException {
        FileReader fr1 = new FileReader(new File("./testData/gh_locations.json"));
        JSONObject ghJsonObject = new JSONObject(new JSONTokener(fr1));
        String[] randomRegionWithLocation = getRandomRegionWithLocation("gh", ghJsonObject);

        addressDetails.put("region", randomRegionWithLocation[0]);
        addressDetails.put("location", randomRegionWithLocation[1]);

        countryFields.put("ghana_card", nationIDCard);
    }

    private static void populateUgandaAddressDetails(Faker faker, JSONObject addressDetails, JSONObject countryFields, String nationIDCard) throws FileNotFoundException {
        FileReader fr1 = new FileReader(new File("./testData/ug_locations.json"));
        JSONObject ugJsonObject = new JSONObject(new JSONTokener(fr1));
        String[] randomRegionWithLocation = getRandomRegionWithLocation("ug", ugJsonObject);

        addressDetails.put("district", randomRegionWithLocation[0]);
        addressDetails.put("county", randomRegionWithLocation[1]);
        addressDetails.put("sub_county", randomRegionWithLocation[2]);
        addressDetails.put("parish", randomRegionWithLocation[3]);
        addressDetails.put("village", randomRegionWithLocation[4]);
        addressDetails.put("building", faker.address().buildingNumber());
        addressDetails.put("room", faker.address().streetName());
        addressDetails.put("floor", faker.address().streetAddressNumber());

        countryFields.put("nin", nationIDCard);
        countryFields.put("uganda_id", faker.numerify("001######"));
    }

    private static void populateZambiaAddressDetails(JSONObject addressDetails, JSONObject countryFields, String nationIDCard) throws FileNotFoundException {
        FileReader fr1 = new FileReader(new File("./testData/zm_locations.json"));
        JSONObject zmJsonObject = new JSONObject(new JSONTokener(fr1));
        String[] randomRegionWithLocation = getRandomRegionWithLocation("zm", zmJsonObject);

        addressDetails.put("province", randomRegionWithLocation[0]);
        addressDetails.put("district", randomRegionWithLocation[1]);

        countryFields.put("national_id", nationIDCard);
    }

}
