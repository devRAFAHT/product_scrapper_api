package github.com.devrafaht.product_scrapper_api.service.strategy;

import github.com.devrafaht.product_scrapper_api.model.Product;

import java.util.List;

public interface ScrapingStrategy {
    List<Product> scrape(String productName);
    String getSiteName();
}
