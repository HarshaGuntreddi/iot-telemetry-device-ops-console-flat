import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService svc;
    private final TelemetryRepository telemetryRepo;

    public DeviceController(DeviceService svc, TelemetryRepository telemetryRepo) {
        this.svc = svc;
        this.telemetryRepo = telemetryRepo;
    }

    @GetMapping
    public List<Device> list() {
        return svc.listDevices();
    }

    @GetMapping("/alerts")
    public List<Alert> alerts() {
        return svc.listActiveAlerts();
    }

    @GetMapping("/{id}/telemetry")
    public List<Telemetry> recent(@PathVariable String id) {
        return telemetryRepo.findTop50ByDeviceIdOrderByTsDesc(id);
    }
}
