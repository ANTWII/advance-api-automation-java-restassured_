package payload;

public class CreateSurveyV2_Payload {

    private String type;
    private String question_id;
    private int duration;
    private String answer_id;
    private Object answer; // Changed to Object to accept both String and other types
    private String full_name;
    private String phone_number;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getQuestion_id() {
        return question_id;
    }

    public void setQuestion_id(String question_id) {
        this.question_id = question_id;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getAnswer_id() {
        return answer_id;
    }

    public void setAnswer_id(String answer_id) {
        this.answer_id = answer_id;
    }

    public Object getAnswer() { // Returns Object to handle both String and other types
        return answer;
    }

    public void setAnswer(Object answer) { // Accepts both String and other objects
        this.answer = answer;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }
}
