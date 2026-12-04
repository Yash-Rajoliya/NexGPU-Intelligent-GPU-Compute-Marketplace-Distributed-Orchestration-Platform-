
## 2. Capacity service

### 37. `services/capacity-service/src/main/java/com/dgcm/capacity/CapacityServiceApplication.java`

```java
package com.dgcm.capacity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.dgcm.capacity.domain")
@EnableJpaRepositories(basePackages = "com.dgcm.capacity.repository")
public class CapacityServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CapacityServiceApplication.class, args);
    }
}