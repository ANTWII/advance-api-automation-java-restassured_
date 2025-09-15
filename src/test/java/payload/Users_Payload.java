package payload;

public class Users_Payload {

    String pincode;
    String issuer;
    String phone_number;
    String answer;

    String profile_picture_file;
    Question_Payload question;
    public String getProfile_picture_file() {
        return profile_picture_file;
    }

    public void setProfile_picture_file(String profile_picture_file) {
        this.profile_picture_file = profile_picture_file;
    }


    public Question_Payload getQuestion() {
        return question;
    }

    public void setQuestion(Question_Payload Question) {
        question = Question;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }





}
