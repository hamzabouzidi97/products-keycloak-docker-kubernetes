package com.docker.core.service.impl;

import com.docker.core.dto.input.ProductDto;
import com.docker.core.entity.Product;
import com.docker.core.mapper.ProductMapper;
import com.docker.core.repository.ProductRepository;
import com.docker.core.service.IProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public List<ProductDto> save(List<ProductDto> productDtos) {
       log.info("Saving {} products ",productDtos.size());





        List<Product> products = productMapper.toEntities(productDtos);
        var savedProducts = productRepository.saveAll(products);
        return productMapper.toDtos(savedProducts);
    }
}
