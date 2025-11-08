import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/telemetry")
public class IngestController {

    private final TelemetryRepository telemetryRepo;
    private final DeviceService deviceService;

    public IngestController(TelemetryRepository telemetryRepo, DeviceService deviceService) {
        this.telemetryRepo = telemetryRepo;
        this.deviceService = deviceService;
    }

    @PostMapping
    public ResponseEntity<Void> ingest(
            @Valid @RequestBody TelemetryIngestRequest body,
            @RequestHeader(value = "X-Device-Model", required = false) String model,
            @RequestHeader(value = "X-Device-Firmware", required = false) String firmware,
            @RequestHeader(value = "X-Device-Location", required = false) String location,
            @RequestHeader(value = "X-Real-IP", required = false) String realIp,
            @RequestHeader(value = "X-Forwarded-For", required = false) String xff
    ) {
        String clientIp = realIp != null ? realIp :
                (xff != null ? xff.split(",")[0].trim() : "unknown");

        deviceService.touchDevice(body.getDeviceId(),
                model != null ? model : "esp32/spresense",
                firmware != null ? firmware : "unknown",
                location != null ? location : "unknown",
                clientIp);

        Telemetry t = new Telemetry();
        t.setDeviceId(body.getDeviceId());
        t.setTs(Instant.now());
        t.setTemperature(body.getTemperature());
        t.setBattery(body.getBattery());
        t.setStatus(body.getStatus());
        t.setMeta(body.getMeta());
        telemetryRepo.save(t);

        return ResponseEntity.accepted().build();
    }
}
