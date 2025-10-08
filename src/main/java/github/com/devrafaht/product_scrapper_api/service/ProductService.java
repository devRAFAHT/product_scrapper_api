package github.com.devrafaht.product_scrapper_api.service;

import github.com.devrafaht.product_scrapper_api.model.Product;
import github.com.devrafaht.product_scrapper_api.service.strategy.ScrapingStrategy;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final List<ScrapingStrategy> scrapingStrategies;

    @PostConstruct
    public void init() {
        System.out.println("Estratégias de scraping carregadas: " +
                scrapingStrategies.stream()
                        .map(ScrapingStrategy::getSiteName)
                        .collect(Collectors.joining(", ")));
    }

    public Page<Product> findByName(String name, Pageable pageable) {
        List<Product> allProducts = scrapingStrategies.parallelStream()
                .flatMap(strategy -> {
                    System.out.println("Executando strategy: " + strategy.getSiteName());
                    return strategy.scrape(name).stream();
                })
                .collect(Collectors.toList());

        allProducts.sort(Comparator.comparing(Product::getCurrentPrice));

        return paginateList(allProducts, pageable);
    }

    private Page<Product> paginateList(List<Product> fullList, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), fullList.size());

        if (start > fullList.size()) {
            return Page.empty(pageable);
        }

        return new PageImpl<>(fullList.subList(start, end), pageable, fullList.size());
    }

}
