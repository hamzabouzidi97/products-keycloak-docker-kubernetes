package com.docker.core.controller;

import com.docker.core.dto.input.ProductDto;
import com.docker.core.service.IProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@Slf4j
@RequiredArgsConstructor
public class ProductController {

    private final IProductService productService;

    @GetMapping
    public String helloProduct(){
        return "Hello product";
    }

    @PostMapping
    public List<ProductDto> save(@RequestBody  List<ProductDto> productDtos){
      return  productService.save(productDtos);
    }

}
