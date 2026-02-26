package pl.edu.shop.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Security security = new Security();
    private Cors cors = new Cors();
    private Storage storage = new Storage();
    private Shop shop = new Shop();

    @Data
    public static class Security {
        private Jwt jwt = new Jwt();
        @Data
        public static class Jwt {
            private String secret;
            private long expirationSeconds;
        }
    }

    @Data
    public static class Cors {
        private String allowedOrigins;
    }

    @Data
    public static class Storage {
        private String uploadDir;
    }

    @Data
    public static class Shop {
        private String currency;
    }
}
