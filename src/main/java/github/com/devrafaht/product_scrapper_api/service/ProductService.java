package github.com.devrafaht.product_scrapper_api.service;

import github.com.devrafaht.product_scrapper_api.model.Product;
import github.com.devrafaht.product_scrapper_api.service.strategy.ScrapingStrategy;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final List<ScrapingStrategy> scrapingStrategies;


    @PostConstruct
    public void init() {
        log.info("Estratégias de scraping carregadas: {}",
                scrapingStrategies.stream()
                        .map(ScrapingStrategy::getSiteName)
                        .collect(Collectors.joining(", ")));
    }

    @Cacheable(value = "products", key = "#name")
    public List<Product> findByName(String name) {
        log.info("Executndo scraping para: '{}'", name);

        List<Product> products = scrapingStrategies.parallelStream()
                .flatMap(strategy -> {
                    log.debug("Executando strategy: {}", strategy.getSiteName());
                    return strategy.scrape(name).stream();
                })
                .filter(this::isProductValid)
                .sorted(Comparator.comparing(Product::getCurrentPrice))
                .collect(Collectors.toList());

        log.info("Encontrados {} produtos válidos no total.", products.size());

        return products;
    }
    private boolean isProductValid(Product product) {
        boolean hasGoodAssessment = product.getAssessment().compareTo(BigDecimal.valueOf(3.8)) >= 0;
        boolean hasEnoughReviews = product.getReviewCount() >= 50;

        return hasGoodAssessment && hasEnoughReviews;
    }
}