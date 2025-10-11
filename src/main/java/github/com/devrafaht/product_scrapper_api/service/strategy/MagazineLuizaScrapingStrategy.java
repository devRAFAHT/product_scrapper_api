package github.com.devrafaht.product_scrapper_api.service.strategy;

import github.com.devrafaht.product_scrapper_api.model.Product;
import github.com.devrafaht.product_scrapper_api.infra.SeleniumPageFetcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static github.com.devrafaht.product_scrapper_api.util.ParsingUtils.parseBigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class MagazineLuizaScrapingStrategy implements ScrapingStrategy {

    private static final String BASE_URL = "https://www.magazineluiza.com.br/busca/";
    private final SeleniumPageFetcher seleniumPageFetcher;

    @Override
    public List<Product> scrape(String productName) {
        List<Product> products = scrapeSearchPage(productName);
        log.info("Encontrados {} produtos na página da Magazine Luiza.", products.size());
        return products;
    }

    @Override
    public String getSiteName() {
        return "Magazine Luiza";
    }

    private List<Product> scrapeSearchPage(String productName) {
        String searchUrl = BASE_URL + productName.replace(" ", "+");
        try {
            By waitLocator = By.cssSelector("ul[data-testid='list'] li");
            Document document = seleniumPageFetcher.getPageWithSelenium(searchUrl, "https://www.google.com/", waitLocator);
            Elements productItems = document.select("ul[data-testid='list'] li");

            return productItems.stream().map(productEl -> {
                Element linkElement = productEl.selectFirst("a[data-testid='product-card-container']");
                if (linkElement == null) {
                    return null;
                }

                Element titleElement = linkElement.selectFirst("h2[data-testid='product-title']");
                Element currentPriceElement = linkElement.selectFirst("p[data-testid='price-value']");

                if (titleElement == null || currentPriceElement == null) {
                    return null;
                }

                try {
                    Product product = new Product();
                    product.setMarketPlace("Magazine Luiza");
                    product.setTitle(titleElement.text());
                    product.setUrl("https://www.magazineluiza.com.br" + linkElement.attr("href"));
                    product.setCurrentPrice(parseBigDecimal(currentPriceElement.text()));

                    Element originalPriceElement = linkElement.selectFirst("p[data-testid='price-original']");
                    if (originalPriceElement != null) {
                        product.setOriginalPrice(parseBigDecimal(originalPriceElement.text()));
                    }

                    Element reviewElement = linkElement.selectFirst("div[data-testid='review'] span");
                    if (reviewElement != null) {
                        String reviewText = reviewElement.text();
                        String ratingValue = reviewText.split(" ")[0];
                        product.setAssessment(new BigDecimal(ratingValue.replace(",", ".")));
                        String reviewsCountValue = reviewText.substring(reviewText.indexOf('(') + 1, reviewText.indexOf(')'));
                        product.setReviewCount(Integer.parseInt(reviewsCountValue));
                    }

                    Element imageElement = linkElement.selectFirst("img[data-testid='image']");
                    if (imageElement != null) {
                        product.setImgUrl(imageElement.attr("src"));
                    }

                    return product;
                } catch (Exception e) {
                    log.error("Erro ao parsear um item de produto do Magazine Luiza.", e);
                    return null;
                }
            }).filter(Objects::nonNull).collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Erro fatal ao carregar ou fazer scraping na URL do Magazine Luiza: {}", searchUrl, e);
            return Collections.emptyList();
        }
    }
}