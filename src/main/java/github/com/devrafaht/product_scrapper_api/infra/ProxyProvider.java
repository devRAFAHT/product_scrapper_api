package github.com.devrafaht.product_scrapper_api.infra;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class ProxyProvider {

    private static final List<String> PROXIES = List.of(
            //"177.36.71.32:8080"
    );
    private static final Random RANDOM = new Random();

    public String getRandomProxy() {
        if (PROXIES == null || PROXIES.isEmpty()) {
            return null;
        }
        return PROXIES.get(RANDOM.nextInt(PROXIES.size()));
    }
}
