package payload;

public class CreateSavings_Payload {

    float amount;

    String payment_method_id;


    public void setAmount(float amount) {
        this.amount = amount;
    }
    public float getAmount() {
        return amount;
    }

    public void setpayment_method_id(String payment_method_id) {
        this.payment_method_id = payment_method_id;
    }
    public String getpayment_method_id() {
        return payment_method_id;
    }
}
