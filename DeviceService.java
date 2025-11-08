import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository devices;
    private final AlertRepository alerts;
    private final long offlineThresholdSeconds;

    public DeviceService(DeviceRepository devices,
                         AlertRepository alerts,
                         @Value("${app.offline.thresholdSeconds}") long offlineThresholdSeconds) {
        this.devices = devices;
        this.alerts = alerts;
        this.offlineThresholdSeconds = offlineThresholdSeconds;
    }

    public Device touchDevice(String id, String model, String firmware, String location, String ip) {
        Instant now = Instant.now();
        Device d = devices.findById(id).orElseGet(() -> {
            Device nd = new Device();
            nd.setId(id);
            nd.setFirstSeen(now);
            return nd;
        });
        d.setModel(model);
        d.setFirmware(firmware);
        d.setLocation(location);
        d.setLastIp(ip);
        d.setLastSeen(now);
        d.setOfflineAlertRaised(false);
        return devices.save(d);
    }

    public void evaluateOfflineAlerts() {
        Instant now = Instant.now();
        List<Device> all = devices.findAll();
        for (Device d : all) {
            if (d.getLastSeen() == null) continue;
            long age = now.getEpochSecond() - d.getLastSeen().getEpochSecond();
            if (age > offlineThresholdSeconds && !d.isOfflineAlertRaised()) {
                Alert a = new Alert();
                a.setDeviceId(d.getId());
                a.setType("offline");
                a.setMessage("device offline threshold hit");
                a.setCreatedAt(now);
                a.setCleared(false);
                alerts.save(a);
                d.setOfflineAlertRaised(true);
                devices.save(d);
            }
        }
    }

    public List<Device> listDevices() {
        return devices.findAll();
    }

    public List<Alert> listActiveAlerts() {
        return alerts.findByClearedFalse();
    }
}
