package payload;

public class LoanInstallmentSchedule_Payload {

    public double loan_amount;
    public String product_name;
    public int installments_count;
    public int first_repayment_period;
    public double getLoan_amount() {
        return loan_amount;
    }

    public void setLoan_amount(double loan_amount) {
        this.loan_amount = loan_amount;
    }

    public String getProduct_name() {
        return product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public int getInstallments_count() {
        return installments_count;
    }

    public void setInstallments_count(int installments_count) {
        this.installments_count = installments_count;
    }

    public int getFirst_repayment_period() {
        return first_repayment_period;
    }

    public void setFirst_repayment_period(int first_repayment_period) {
        this.first_repayment_period = first_repayment_period;
    }


}
