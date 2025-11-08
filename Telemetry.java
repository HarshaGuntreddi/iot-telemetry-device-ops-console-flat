import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "telemetry")
public class Telemetry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 64, nullable = false)
    private String deviceId;

    private Instant ts;

    private Double temperature;

    private Double battery;

    private String status;

    private String meta;

    public Long getId() { return id; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public Instant getTs() { return ts; }
    public void setTs(Instant ts) { this.ts = ts; }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public Double getBattery() { return battery; }
    public void setBattery(Double battery) { this.battery = battery; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMeta() { return meta; }
    public void setMeta(String meta) { this.meta = meta; }
}
