package com.docker.core.service;

import com.docker.core.dto.input.ProductDto;
import com.docker.core.entity.Product;

import java.util.List;

public interface IProductService {

    List<ProductDto> save(List<ProductDto> productDtos);
}
