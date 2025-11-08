import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TelemetryIngestRequest {

    @NotBlank
    private String deviceId;

    @NotNull
    private Double temperature;

    @NotNull
    private Double battery;

    private String status;

    private String meta;

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public Double getBattery() { return battery; }
    public void setBattery(Double battery) { this.battery = battery; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMeta() { return meta; }
    public void setMeta(String meta) { this.meta = meta; }
}
