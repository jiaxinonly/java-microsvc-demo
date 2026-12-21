package demo.ms.inventory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/healthz")
    public ResponseEntity<Map<String, Object>> healthz() {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("service", "inventory-service");
        if (Faults.crashing()) {
            body.put("status", "unhealthy");
            return ResponseEntity.status(500).body(body);
        }
        body.put("status", "ok");
        return ResponseEntity.ok(body);
    }
}
