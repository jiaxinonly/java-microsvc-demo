package demo.ms.order;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * 故障注入开关，通过环境变量控制，便于给 Ops Agent 制造可用排查的场景：
 *   FAULT_LATENCY_MS  /work 增加响应延迟（毫秒）
 *   FAULT_ERROR_RATE  0~1，按概率返回 500
 *   FAULT_CRASH       true 时 /healthz 返回 500，触发 liveness 重启
 */
final class Faults {

    private static final long LATENCY_MS = Long.parseLong(System.getenv().getOrDefault("FAULT_LATENCY_MS", "0"));
    private static final double ERROR_RATE = Double.parseDouble(System.getenv().getOrDefault("FAULT_ERROR_RATE", "0"));
    private static final boolean CRASH = Boolean.parseBoolean(System.getenv().getOrDefault("FAULT_CRASH", "false"));
    private static final Random RANDOM = new Random();

    private Faults() {
    }

    static void sleep() {
        if (LATENCY_MS > 0) {
            try {
                Thread.sleep(LATENCY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static boolean shouldFail() {
        return ERROR_RATE > 0 && RANDOM.nextDouble() < ERROR_RATE;
    }

    static boolean crashing() {
        return CRASH;
    }

    static ResponseEntity<Map<String, Object>> injectedError(String service) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("service", service);
        body.put("error", "injected fault");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
