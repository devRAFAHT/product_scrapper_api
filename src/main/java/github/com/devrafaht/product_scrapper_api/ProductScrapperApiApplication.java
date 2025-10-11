package github.com.devrafaht.product_scrapper_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ProductScrapperApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProductScrapperApiApplication.class, args);
	}

}
