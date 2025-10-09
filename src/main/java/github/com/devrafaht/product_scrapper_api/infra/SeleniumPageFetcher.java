package github.com.devrafaht.product_scrapper_api.infra;

import github.com.devrafaht.product_scrapper_api.service.WebDriverFactory;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class SeleniumPageFetcher {

    private final WebDriverFactory webDriverFactory;
    private final ProxyProvider proxyProvider;

    public Document getPageWithSelenium(String url, String referer, By waitLocator) {
        String proxy = proxyProvider.getRandomProxy();
        WebDriver driver = webDriverFactory.createWebDriver(proxy);
        try {
            if (referer != null && !referer.isEmpty()) {
                driver.get(referer);
            }
            driver.get(url);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            wait.until(ExpectedConditions.presenceOfElementLocated(waitLocator));

            String pageSource = driver.getPageSource();
            return Jsoup.parse(pageSource);
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
