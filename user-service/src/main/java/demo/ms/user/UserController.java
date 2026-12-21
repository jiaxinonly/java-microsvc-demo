package demo.ms.user;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class UserController {

    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable("id") String id) {
        Faults.sleep();
        if (Faults.shouldFail()) {
            return Faults.injectedError("user-service");
        }

        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("service", "user-service");
        body.put("userId", id);
        body.put("profile", "demo-user-" + id);
        return ResponseEntity.ok(body);
    }
}
