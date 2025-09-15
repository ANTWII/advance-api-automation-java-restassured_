package payload;

public class USSD_Payload {
    String national_id;
    String  caller_phone_number;
    String  phone_number;
    String  pincode;
    public String getNational_id() {
        return national_id;
    }

    public void setNational_id(String national_id) {
        this.national_id = national_id;
    }

    public String getCaller_phone_number() {
        return caller_phone_number;
    }

    public void setCaller_phone_number(String caller_phone_number) {
        this.caller_phone_number = caller_phone_number;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }


}

