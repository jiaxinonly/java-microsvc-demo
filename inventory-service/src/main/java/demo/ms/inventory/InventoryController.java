package demo.ms.inventory;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class InventoryController {

    private final StringRedisTemplate redis;

    public InventoryController(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @GetMapping("/inventory/{id}")
    public ResponseEntity<Map<String, Object>> getInventory(@PathVariable("id") String id) {
        Faults.sleep();
        if (Faults.shouldFail()) {
            return Faults.injectedError("inventory-service");
        }

        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("service", "inventory-service");
        body.put("sku", "SKU-" + id);
        try {
            Long count = redis.opsForValue().increment("stock:visited:" + id);
            body.put("redis", "ok");
            body.put("visitCount", count);
        } catch (Exception e) {
            body.put("redis", "error: " + e.getClass().getSimpleName());
            return ResponseEntity.status(503).body(body);
        }
        return ResponseEntity.ok(body);
    }
}
