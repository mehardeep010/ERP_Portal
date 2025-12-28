package edu.univ.erp.domain;

public class Setting {
    public static final String KEY_MAINTENANCE_MODE = "maintenance_mode";
    
    private String settingKey;
    private String settingValue;

    public Setting() {}

    public Setting(String settingKey, String settingValue) {
        this.settingKey = settingKey;
        this.settingValue = settingValue;
    }

    // Getters and Setters
    public String getSettingKey() { return settingKey; }
    public void setSettingKey(String settingKey) { this.settingKey = settingKey; }

    public String getSettingValue() { return settingValue; }
    public void setSettingValue(String settingValue) { this.settingValue = settingValue; }

    @Override
    public String toString() {
        return "Key: " + settingKey + "\n" +
               "Value: " + settingValue;
    }
}