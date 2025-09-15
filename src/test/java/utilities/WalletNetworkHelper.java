package utilities;

import com.github.javafaker.Faker;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;



public class WalletNetworkHelper {

    private static final String FILE_PATH = "testData/walletNetworks.json";
    private static String network;

    public static JSONObject createpaymentmethod(String network, String country) throws FileNotFoundException {
            Faker faker = new Faker(new Locale("en"));
            LocalDateTime randomDateTime = faker.date().past(1, TimeUnit.DAYS).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDateTime();
            String formattedDateTime = randomDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));

            String originalNumber = generatePhoneNumber(network,country, faker);
            String modifiedNumber = originalNumber.replaceFirst("^(233|256|260)", "0").replaceAll("\\s", "");

            File file = new File("src/test/java/payload/CreatePaymentMethod.json");
            FileReader fileReader = new FileReader(file);
            JSONTokener jsonTokener = new JSONTokener(fileReader);
            JSONObject requestBody = new JSONObject(jsonTokener);

            requestBody.put("title", "ADD PAYMENT METHOD");
            requestBody.put("type", "MOMO");
            requestBody.put("default", String.valueOf(faker.bool().bool()));
            requestBody.put("archived", String.valueOf(faker.bool().bool()));
            requestBody.put("archived_at", formattedDateTime);
            requestBody.put("owner_name", faker.name().name());

            JSONObject dataDetails = requestBody.getJSONObject("data");
            dataDetails.put("wallet_id", modifiedNumber);
            dataDetails.put("network", network);

            return requestBody;
        }


    public static String getExpectedNetwork(String mobilewalletId, String country) {
        try (FileReader reader = new FileReader(FILE_PATH)) {
            // Load JSON file
            JSONObject jsonObject = new JSONObject(new JSONTokener(reader));

            // Validate if the country exists in the JSON
            if (!jsonObject.has(country)) {
                return null;
            }

            // Extract the country-specific network mappings
            JSONObject countryNetworks = jsonObject.getJSONObject(country);

            // Remove leading zero and extract first two digits
            String firstTwoDigits = mobilewalletId.replaceFirst("^0", "").substring(0, 2);

            // Iterate through network providers to find a matching prefix
            for (String network : countryNetworks.keySet()) {
                for (Object prefix : countryNetworks.getJSONArray(network)) {
                    if (firstTwoDigits.equals(prefix.toString())) {
                        return network;
                    }
                }
            }

            return null; // No matching network found
        } catch (IOException e) {
            throw new RuntimeException("Failed to load wallet networks JSON file", e);
        }
    }





        private static Map<String, Map<String, List<String>>> walletNetworks;

        // Load JSON once when the class is first used
        static {
            loadWalletNetworks();
        }

        private static void loadWalletNetworks() {
            try (FileReader reader = new FileReader(FILE_PATH)) {
                JSONObject jsonObject = new JSONObject(new JSONTokener(reader));
                walletNetworks = new HashMap<>();

                for (String country : jsonObject.keySet()) {
                    JSONObject countryData = jsonObject.getJSONObject(country);
                    Map<String, List<String>> countryNetworks = new HashMap<>();

                    for (String network : countryData.keySet()) {
                        List<String> prefixes = new ArrayList<>();
                        countryData.getJSONArray(network).forEach(p -> prefixes.add(p.toString()));
                        countryNetworks.put(network, prefixes);
                    }

                    walletNetworks.put(country, countryNetworks);
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to load wallet networks JSON file", e);
            }
        }
    ///overloaded method

        public static String generatePhoneNumber(String selectedNetwork,String country, Faker faker) {
            if (!walletNetworks.containsKey(country)) {
                throw new IllegalArgumentException("Unsupported country: " + country);
            }

            Map<String, List<String>> countryNetworks = walletNetworks.get(country);

            network=selectedNetwork;

            // Select a random prefix from the chosen network
            List<String> prefixes = countryNetworks.get(network);
            String selectedPrefix = prefixes.get(faker.random().nextInt(prefixes.size()));

            // Generate the rest of the phone number (7 random digits)
            String restOfNumber = faker.numerify("#######");

            // Get country code
            String countryCode = getCountryCode(country);
            String phoneNumber = countryCode + " " + selectedPrefix + restOfNumber;

            System.out.println("Generated Phone Number: " + phoneNumber + " (Network: " + network + ")");
            return phoneNumber;
        }


///overloaded method
    public static String generatePhoneNumber(String country, Faker faker) {
        if (!walletNetworks.containsKey(country)) {
            throw new IllegalArgumentException("Unsupported country: " + country);
        }

        Map<String, List<String>> countryNetworks = walletNetworks.get(country);

        // Select a random network provider
         List<String> networks = new ArrayList<>(countryNetworks.keySet());
         String selectedNetwork = networks.get(faker.random().nextInt(networks.size()));


        // Select a random prefix from the chosen network
        List<String> prefixes = countryNetworks.get(selectedNetwork);
        String selectedPrefix = prefixes.get(faker.random().nextInt(prefixes.size()));

        // Generate the rest of the phone number (7 random digits)
        String restOfNumber = faker.numerify("#######");

        // Get country code
        String countryCode = getCountryCode(country);
        String phoneNumber = countryCode + " " + selectedPrefix + restOfNumber;

        System.out.println("Generated Phone Number: " + phoneNumber + " (Network: " + selectedNetwork + ")");
        return phoneNumber;
    }

        private static String getCountryCode(String country) {
            switch (country.toLowerCase()) {
                case "gh": return "233";
                case "ug": return "256";
                case "zm": return "260";
                default: throw new IllegalArgumentException("Unsupported country: " + country);
            }
        }

        public static String generateFormattedPhoneNumber(String country, Faker faker) {
            return "+" + generatePhoneNumber(country, faker).replaceAll("\\s", "");
        }
    }


