package github.com.devrafaht.product_scrapper_api.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor @NoArgsConstructor
@Getter @Setter
public class Product {
    private String title;
    private BigDecimal originalPrice;
    private BigDecimal currentPrice;
    private BigDecimal assessment;
    private Integer reviewCount;
    private Integer amountOfSales;
    private String url;
    private String imgUrl;
    private String marketPlace;
}
