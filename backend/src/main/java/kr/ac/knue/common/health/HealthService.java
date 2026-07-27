package kr.ac.knue.common.health;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    private final HealthMapper healthMapper;

    public HealthService(HealthMapper healthMapper) {
        this.healthMapper = healthMapper;
    }

    public Map<String, Object> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("time", OffsetDateTime.now().toString());
        body.put("service", "faculty-common");
        body.put("versionBom", versionBom());
        return body;
    }

    private Map<String, Object> versionBom() {
        Map<String, Object> bom = new LinkedHashMap<>();
        for (Map<String, Object> row : healthMapper.findActiveVersionBom()) {
            Object key = row.get("componentKey");
            if (key != null) {
                bom.put(String.valueOf(key), row);
            }
        }
        return bom;
    }
}
