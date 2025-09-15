package utilities;

import java.util.Random;

public class GenerateID {

    //generate a random ghana card number
    public static String generatedNationID(String country) {
        if (country.equalsIgnoreCase("gh")) {
            String prefix = "GHA";
            String middlePart = String.format("%09d", new Random().nextInt(1000000000));
            String lastPart = String.valueOf(new Random().nextInt(10)); // Generates a random single digit (0-9)
            return String.format("%s-%s-%s", prefix, middlePart, lastPart);
        } else if (country.equalsIgnoreCase("ug")) {
            String prefix = "CM";
            String middlePart = String.format("%08d", new Random().nextInt(100000000));
            String suffix = "L2EH";
            return String.format("%s%s%s", prefix, middlePart, suffix);
        }
        else if (country.equalsIgnoreCase("zm")) {
            // Generates a Zambia ID in the format: 216802/55/1
            String part1 = String.format("%06d", new Random().nextInt(1000000));
            String part2 = String.format("%02d", new Random().nextInt(100));
            String part3 = String.valueOf(new Random().nextInt(10));
            return String.format("%s/%s/%s", part1, part2, part3);
        }
        else {

            // Default case for other countries or invalid input
            String prefix = "DEF";
            String middlePart = String.format("%08d", new Random().nextInt(100000000));
            String lastPart = String.valueOf(new Random().nextInt(10)); // Generates a random single digit (0-9)
            return String.format("%s-%s-%s", prefix, middlePart, lastPart);
        }
    }


}
