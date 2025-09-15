package payload;

public class CreateLoan_Payload {

    public String reason;
    public int installments_count;
    public double amount;
    public String first_repayment_date;
    public String session_id;
    public DeviceInfo_Payload device_info;
    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getInstallments_count() {
        return installments_count;
    }

    public void setInstallments_count(int installments_count) {
        this.installments_count = installments_count;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getFirst_repayment_date() {
        return first_repayment_date;
    }

    public void setFirst_repayment_date(String first_repayment_date) {
        this.first_repayment_date = first_repayment_date;
    }

    public String getSession_id() {
        return session_id;
    }

    public void setSession_id(String session_id) {
        this.session_id = session_id;
    }

    public DeviceInfo_Payload getDevice_info() {
        return device_info;
    }

    public void setDevice_info(DeviceInfo_Payload device_info) {
        this.device_info = device_info;
    }


}
