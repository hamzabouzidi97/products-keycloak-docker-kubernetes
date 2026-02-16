package com.docker.core.dto.output;

public record ProductOutputDto(Long id,
                               String label,
                               CategorySummaryDto categorySummaryDto) {
}
