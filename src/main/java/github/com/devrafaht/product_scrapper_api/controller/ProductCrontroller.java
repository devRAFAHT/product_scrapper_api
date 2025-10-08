package github.com.devrafaht.product_scrapper_api.controller;

import github.com.devrafaht.product_scrapper_api.dto.PageableDto;
import github.com.devrafaht.product_scrapper_api.model.Product;
import github.com.devrafaht.product_scrapper_api.dto.ProductResponseDto;
import github.com.devrafaht.product_scrapper_api.dto.mapper.Mapper;
import github.com.devrafaht.product_scrapper_api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductCrontroller {

    private final ProductService service;
    private final Mapper mapper;

    @GetMapping(value = "/find-by-name", params = "name")
    public ResponseEntity<PageableDto> findByName(@RequestParam("name") String name, Pageable pageable){
        PageableDto products = mapper.map(service.findByName(name, pageable), PageableDto.class);
        return ResponseEntity.ok(products);
    }

}
