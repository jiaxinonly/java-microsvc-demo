package demo.ms.order;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class OrderController {

    private final RestTemplate restTemplate;

    public OrderController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable("id") String id) {
        Faults.sleep();
        if (Faults.shouldFail()) {
            return Faults.injectedError("order-service");
        }

        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("service", "order-service");
        body.put("orderId", id);
        body.put("orderState", "CONFIRMED");
        body.put("priority", "NORMAL");

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> inventory = restTemplate.getForObject(
                    "http://inventory-service/inventory/" + id, Map.class);
            body.put("inventory", inventory);
        } catch (Exception e) {
            body.put("inventoryError", e.getClass().getSimpleName() + ": " + e.getMessage());
            return ResponseEntity.status(502).body(body);
        }

        return ResponseEntity.ok(body);
    }
}
