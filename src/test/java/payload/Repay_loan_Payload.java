package payload;

import java.math.BigDecimal;

public class Repay_loan_Payload {

    BigDecimal amount;

    String payment_method_id;


    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    public BigDecimal getAmount() {
        return amount;
    }

    public void setpayment_method_id(String payment_method_id) {
        this.payment_method_id = payment_method_id;
    }
    public String getpayment_method_id() {
        return payment_method_id;
    }
}
