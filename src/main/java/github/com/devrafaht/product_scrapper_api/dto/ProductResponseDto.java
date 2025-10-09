package github.com.devrafaht.product_scrapper_api.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductResponseDto {
    private String title;
    private BigDecimal originalPrice;
    private BigDecimal currentPrice;
    private BigDecimal assessment;
    private Integer amountOfSales;
    private Integer reviewCount;
    private String url;
    private String imgUrl;
    private String marketPlace;
}
