package payload;

public class Pincode_Payload {

    String pincode;
    String issuer;
    String auth_token;
    public String getauth_token() {return auth_token;}
    public void setauth_token(String auth_token) {
        this.auth_token = auth_token;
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


}
