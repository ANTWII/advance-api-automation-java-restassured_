package payload;

public class DeviceInfo_Payload {

    public String device_id;
    public String platform;
    public String platform_version;
    public String android_id;
    public String client_version;
    public Object client_ip;
    public String device_model;
    public String kochava_id;

    public String getAppsflyer_id() {
        return appsflyer_id;
    }

    public void setAppsflyer_id(String appsflyer_id) {
        this.appsflyer_id = appsflyer_id;
    }

    public String appsflyer_id;
    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getPlatform_version() {
        return platform_version;
    }

    public void setPlatform_version(String platform_version) {
        this.platform_version = platform_version;
    }

    public String getAndroid_id() {
        return android_id;
    }

    public void setAndroid_id(String android_id) {
        this.android_id = android_id;
    }

    public String getClient_version() {
        return client_version;
    }

    public void setClient_version(String client_version) {
        this.client_version = client_version;
    }

    public Object getClient_ip() {
        return client_ip;
    }

    public void setClient_ip(Object client_ip) {
        this.client_ip = client_ip;
    }

    public String getDevice_model() {
        return device_model;
    }

    public void setDevice_model(String device_model) {
        this.device_model = device_model;
    }

    public String getKochava_id() {
        return kochava_id;
    }

    public void setKochava_id(String kochava_id) {
        this.kochava_id = kochava_id;
    }


}
