package utilities;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Random;

public class GenerateRandomLocations {
    private static final Random random = new Random();

    public static String[] getRandomRegionWithLocation(String country, JSONObject jsonObject) {
        if (country.equalsIgnoreCase("gh")) {
            return getRandomRegionAndLocationFromGH(jsonObject);
        } else if (country.equalsIgnoreCase("ug")) {
            return getRandomRegionAndLocationFromUG(jsonObject);
        } else if (country.equalsIgnoreCase("zm")) {
            return getRandomRegionAndLocationFromZM(jsonObject);
        } else {
            return new String[]{null};
        }
    }

    /**
     * getRandomRegionAndLocationFromGH is for getting the locations from the Ghana locations json
     */
    private static String[] getRandomRegionAndLocationFromGH(JSONObject jsonObject) {
        JSONObject addressDetails = jsonObject.getJSONObject("address_details");
        JSONArray regionsArray = addressDetails.getJSONArray("regions");

        JSONObject randomRegion = getRandomElementFromJSONArray(regionsArray);
        String regionName = randomRegion.getString("name");
        String randomLocation = getRandomElementFromJSONArrayAsString(randomRegion.getJSONArray("locations"));

        return new String[]{regionName, randomLocation};
    }

    /**
     * getRandomRegionAndLocationFromUG is for getting the locations from the Uganda locations json
     */
    private static String[] getRandomRegionAndLocationFromUG(JSONObject jsonObject) {
        JSONObject districtObject = jsonObject;
        String randomDistrictName = getRandomKeyFromJSONObject(districtObject);
        JSONObject randomDistrict = districtObject.getJSONObject(randomDistrictName);

        String randomCountyName = getRandomKeyFromJSONObject(randomDistrict.getJSONObject("county"));
        JSONObject randomCounty = randomDistrict.getJSONObject("county").getJSONObject(randomCountyName);

        String randomSubCountyName = getRandomKeyFromJSONObject(randomCounty.getJSONObject("sub_county"));
        JSONObject randomSubCounty = randomCounty.getJSONObject("sub_county").getJSONObject(randomSubCountyName);

        String randomParishName = getRandomKeyFromJSONObject(randomSubCounty.getJSONObject("parish"));
        JSONObject randomParish = randomSubCounty.getJSONObject("parish").getJSONObject(randomParishName);

        String randomVillage = getRandomElementFromJSONArrayAsString(randomParish.getJSONArray("village"));

        return new String[]{randomDistrictName, randomCountyName, randomSubCountyName, randomParishName, randomVillage};
    }

    /**
     * getRandomRegionAndLocationFromZM is for getting the locations from the Zambia locations json
     */
    private static String[] getRandomRegionAndLocationFromZM(JSONObject jsonObject) {
        JSONObject addressDetails = jsonObject.getJSONObject("address_details");
        JSONArray provincesArray = addressDetails.getJSONArray("province");

        // Get a random province
        JSONObject randomProvince = getRandomElementFromJSONArray(provincesArray);
        String provinceName = randomProvince.keys().next(); // Get the name of the province
        JSONObject provinceDetails = randomProvince.getJSONObject(provinceName);

        // Get a random district from the province
        JSONArray districtsArray = provinceDetails.getJSONArray("district");
        String randomDistrict = getRandomElementFromJSONArrayAsString(districtsArray);

        return new String[]{provinceName, randomDistrict};
    }

    private static JSONObject getRandomElementFromJSONArray(JSONArray jsonArray) {
        int randomIndex = random.nextInt(jsonArray.length());
        return jsonArray.getJSONObject(randomIndex);
    }

    private static String getRandomElementFromJSONArrayAsString(JSONArray jsonArray) {
        int randomIndex = random.nextInt(jsonArray.length());
        return jsonArray.getString(randomIndex);
    }

    private static String getRandomKeyFromJSONObject(JSONObject jsonObject) {
        String[] keys = JSONObject.getNames(jsonObject);
        return keys[random.nextInt(keys.length)];
    }
}