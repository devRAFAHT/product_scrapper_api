package github.com.devrafaht.product_scrapper_api.controller;

import github.com.devrafaht.product_scrapper_api.dto.PageableDto;
import github.com.devrafaht.product_scrapper_api.dto.ProductResponseDto;
import github.com.devrafaht.product_scrapper_api.dto.mapper.Mapper;
import github.com.devrafaht.product_scrapper_api.service.GeminiService;
import github.com.devrafaht.product_scrapper_api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductCrontroller {

    private final ProductService service;
    private final Mapper mapper;
    private final GeminiService geminiService;

    @GetMapping(value = "/find-by-name", params = "name")
    public ResponseEntity<PageableDto> findByName(@RequestParam("name") String name, Pageable pageable){
        String nameProduct = geminiService.normalizarNomeProduto(name);
        PageableDto products = mapper.map(service.findByName(nameProduct), pageable, ProductResponseDto.class);
        return ResponseEntity.ok(products);
    }

}
