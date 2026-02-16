package com.docker.core.mapper;

import com.docker.core.dto.input.ProductDto;
import com.docker.core.entity.Product;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(ProductDto productDto);
    ProductDto toDto(Product product);

    List<Product> toEntities(List<ProductDto> productDtos);
    List<ProductDto> toDtos(List<Product> products);
}
