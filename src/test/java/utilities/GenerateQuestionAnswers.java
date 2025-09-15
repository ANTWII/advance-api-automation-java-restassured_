package utilities;

public class GenerateQuestionAnswers {

    //generate answer for Questions
    public static String generateAnswer(String question) {
        if (question.contains("What is your mother's maiden name")) {
            return "John Doe";

        } else if (question.contains("What is the name of your favorite pet?")) {
            return "Dog";

        }
        else if (question.contains("What is the name of your first school?")) {
            return "John teye international school";

        }
        else if (question.contains("What high school did you attend?")) {
            return "Westside High School";

        }
        else if (question.contains("What was the make of your first car?")) {
            return "Toyota";
        } else if (question.contains("What was your favorite food as a child")) {
            return "Pizza";
        } else if (question.contains("In what city were you born")) {
            return "New York";
        } else if (question.contains("Where did you meet your spouse?")) {
            return "Park";
        } else {
            return "Unknown Question";
        }}
}
