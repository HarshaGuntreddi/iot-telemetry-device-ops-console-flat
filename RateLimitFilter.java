import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimitFilter extends OncePerRequestFilter {

    private final int windowSeconds;
    private final int maxRequests;

    private static class Bucket {
        volatile long windowStart;
        AtomicInteger count = new AtomicInteger(0);
    }

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimitFilter(
            @Value("${app.rateLimit.windowSeconds}") int windowSeconds,
            @Value("${app.rateLimit.maxRequests}") int maxRequests) {
        this.windowSeconds = windowSeconds;
        this.maxRequests = maxRequests;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String key = request.getRemoteAddr();
        long now = Instant.now().getEpochSecond();

        Bucket b = buckets.computeIfAbsent(key, k -> {
            Bucket nb = new Bucket();
            nb.windowStart = now;
            return nb;
        });

        synchronized (b) {
            if (now - b.windowStart >= windowSeconds) {
                b.windowStart = now;
                b.count.set(0);
            }
            if (b.count.incrementAndGet() > maxRequests) {
                response.setStatus(429);
                response.getWriter().write("rate limit");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
