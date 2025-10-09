package github.com.devrafaht.product_scrapper_api.service.strategy;

import github.com.devrafaht.product_scrapper_api.model.Product;
import github.com.devrafaht.product_scrapper_api.util.ParsingUtils;
import github.com.devrafaht.product_scrapper_api.infra.SeleniumPageFetcher;
import lombok.RequiredArgsConstructor;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MercadoLivreScrapingStrategy implements ScrapingStrategy {

    private static final String BASE_URL = "https://lista.mercadolivre.com.br/";
    private final SeleniumPageFetcher pageFetcher;

    @Override
    public List<Product> scrape(String productName) {
        List<Product> initialProducts = scrapeSearchPage(productName);
        if (initialProducts.isEmpty()) {
            return Collections.emptyList();
        }

//        List<CompletableFuture<Product>> futures = initialProducts.stream()
//                .map(product -> CompletableFuture.supplyAsync(() -> enrichProductWithDetails(product)))
//                .toList();
//
//        return futures.stream()
//                .map(CompletableFuture::join)
//                .collect(Collectors.toList());

        return initialProducts;
    }

    private List<Product> scrapeSearchPage(String productName) {
        String searchUrl = BASE_URL + productName.replace(" ", "-");
        try {
            By waitLocator = By.cssSelector("div.ui-search-result__wrapper");
            Document document = pageFetcher.getPageWithSelenium(searchUrl, "https://www.google.com/", waitLocator);
            Elements productElements = document.select("div.ui-search-result__wrapper");

            return productElements.stream()
                    .map(productEl -> {
                        Element titleElement = productEl.selectFirst("a.poly-component__title");
                        Element linkElement = productEl.selectFirst("a.poly-component__title");
                        Element currentPriceElement = productEl.selectFirst(".poly-price__current span.andes-money-amount__fraction");

                        if (titleElement == null || currentPriceElement == null || linkElement == null) {
                            return null;
                        }

                        try {
                            Product product = new Product();
                            product.setMarketPlace("Mercado Livre");
                            product.setTitle(titleElement.text());
                            product.setUrl(linkElement.attr("href"));
                            product.setCurrentPrice(ParsingUtils.parseBigDecimal(currentPriceElement.text()));

                            Element originalPriceElement = productEl.selectFirst("s.andes-money-amount--previous span.andes-money-amount__fraction");
                            if (originalPriceElement != null) {
                                product.setOriginalPrice(ParsingUtils.parseBigDecimal(originalPriceElement.text()));
                            }

                            Element assessmentElement = productEl.selectFirst("span.poly-reviews__rating");
                            if (assessmentElement != null) {
                                String ratingText = assessmentElement.text().replace(",", ".");
                                product.setAssessment(new BigDecimal(ratingText));
                            }

                            Element reviewsCountElement = productEl.selectFirst("span.poly-reviews__total");
                            if (reviewsCountElement != null) {
                                String reviewsCountText = reviewsCountElement.text().replaceAll("[^0-9]", "");
                                if (!reviewsCountText.isEmpty()) {
                                    product.setReviewCount(Integer.parseInt(reviewsCountText));
                                }
                            }

                            Element imageElement = productEl.selectFirst("img.poly-component__picture");
                            if (imageElement != null) {
                                String imageUrl = imageElement.hasAttr("data-src")
                                        ? imageElement.attr("data-src")
                                        : imageElement.attr("src");
                                product.setImgUrl(imageUrl);
                            }

                            return product;
                        } catch (NumberFormatException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

//    private Product enrichProductWithDetails(Product product) {
//        String searchUrl = BASE_URL + product.getTitle().replace(" ", "-");
//        try {
//            By waitLocator = By.cssSelector("span.ui-pdp-subtitle");
//            Document productDetailPage = pageFetcher.getPageWithSelenium(product.getUrl(), searchUrl, waitLocator);
//            Element salesElement = productDetailPage.selectFirst("span.ui-pdp-subtitle");
//
//            if (salesElement != null) {
//                Integer salesCount = parseSalesCount(salesElement.text());
//                product.setAmountOfSales(salesCount);
//            }
//        } catch (Exception e) {
//            System.err.println("Falha ao buscar detalhes para o produto (ML): " + product.getUrl());
//        }
//        return product;
//    }

    @Override
    public String getSiteName() {
        return "Mercado Livre";
    }

    private Integer parseSalesCount(String text) {
        if (text == null || !text.contains("vendido")) {
            return null;
        }
        try {
            String[] parts = text.split("\\|");
            String salesPart = parts.length > 1 ? parts[1] : parts[0];
            String numericText = salesPart.toLowerCase()
                    .replace("mil", "000")
                    .replaceAll("[^0-9]", "");
            return numericText.isEmpty() ? null : Integer.parseInt(numericText);
        } catch (Exception e) {
            System.err.println("Não foi possível extrair o número de vendas do texto: " + text);
            return null;
        }
    }
}