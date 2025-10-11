package github.com.devrafaht.product_scrapper_api.service;

import github.com.devrafaht.product_scrapper_api.model.Product;
import github.com.devrafaht.product_scrapper_api.service.strategy.ScrapingStrategy;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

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
        List<Product> allProducts = scrapingStrategies.parallelStream()
                .flatMap(strategy -> {
                    log.debug("Executando strategy: {}", strategy.getSiteName());
                    return strategy.scrape(name).stream();
                })
                .collect(Collectors.toList());

        allProducts.sort(Comparator.comparing(Product::getCurrentPrice));

        log.info("Encontrados {} produtos no total.", allProducts.size());

        return allProducts;
    }

}