package payload;

public class Question_Payload {
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRaw_question() {
        return raw_question;
    }

    public void setRaw_question(String raw_question) {
        this.raw_question = raw_question;
    }

    String id;
    String raw_question;

}
