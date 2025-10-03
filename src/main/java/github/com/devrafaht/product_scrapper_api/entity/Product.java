package github.com.devrafaht.product_scrapper_api.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor @NoArgsConstructor
@Getter @Setter
public class Product {
    private String title;
    private BigDecimal price;
    private double assessment;
    private int amountOfSales;
    private String url;
    private String imgUrl;
}
