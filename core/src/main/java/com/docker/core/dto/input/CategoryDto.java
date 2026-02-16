package com.docker.core.dto.input;

import java.util.List;

public record CategoryDto(Long id, String name, List<ProductDto> products) {
}
