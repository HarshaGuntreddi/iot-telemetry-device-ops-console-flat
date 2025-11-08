import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class OfflineCheckConfig {

    private final DeviceService svc;

    public OfflineCheckConfig(DeviceService svc) {
        this.svc = svc;
    }

    @Scheduled(fixedDelay = 60000)
    public void checkOffline() {
        svc.evaluateOfflineAlerts();
    }
}
