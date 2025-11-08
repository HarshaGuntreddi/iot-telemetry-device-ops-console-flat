import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    @Column(length = 64)
    private String id; // esp32 / spresense id

    private String name;

    private String model;

    private String firmware;

    private String location;

    private Instant firstSeen;

    private Instant lastSeen;

    private String lastIp;

    private boolean offlineAlertRaised;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getFirmware() { return firmware; }
    public void setFirmware(String firmware) { this.firmware = firmware; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Instant getFirstSeen() { return firstSeen; }
    public void setFirstSeen(Instant firstSeen) { this.firstSeen = firstSeen; }

    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }

    public String getLastIp() { return lastIp; }
    public void setLastIp(String lastIp) { this.lastIp = lastIp; }

    public boolean isOfflineAlertRaised() { return offlineAlertRaised; }
    public void setOfflineAlertRaised(boolean offlineAlertRaised) { this.offlineAlertRaised = offlineAlertRaised; }
}
