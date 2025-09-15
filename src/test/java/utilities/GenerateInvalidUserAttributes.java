package utilities;


import com.github.javafaker.Faker;


public class GenerateInvalidUserAttributes {
    private static Faker faker = new Faker();


    public static  String invalidateBearerToken(String userAttribute) {
        if (userAttribute == null || userAttribute.isEmpty()) {
            return userAttribute;
        }
        String[] parts = userAttribute.split("\\.", 3); // header, payload, signature
        String randomStr =  faker.lorem().characters(4);
        String modifiedHeader = parts[0] + randomStr;


        String modifiedToken = modifiedHeader + "." + parts[1] + "." + parts[2];
        return modifiedToken;
    }


    public static String invalidateUserAttribute(String userAttribute) {
        if (userAttribute == null || userAttribute.isEmpty()) {
            return userAttribute;
        }


        char lastChar = userAttribute.charAt(userAttribute.length() - 1);
        char newChar;


        if (Character.isLetter(lastChar)) {
            if (lastChar == 'z') {
                newChar = 'a';
            } else if (lastChar == 'Z') {
                newChar = 'A';
            } else {
                newChar = (char) (lastChar + 1);
            }
        } else if (Character.isDigit(lastChar)) {
            newChar = (lastChar == '9') ? '0' : (char) (lastChar + 1);
        } else {
            newChar = lastChar;
        }
        String invalidUserAttribute = userAttribute.substring(0, userAttribute.length() - 1) + newChar;
        return invalidUserAttribute;
    }


}
