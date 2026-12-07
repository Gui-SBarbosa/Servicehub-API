package com.servicehub.servicehub_api.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SortSanitizer {
    private SortSanitizer() {}

    public static Pageable restrict(Pageable pageable, Set<String> allowedProperties) {
        Sort filtered = Sort.by(pageable.getSort().stream()
                .filter(order -> allowedProperties.contains(order.getProperty()))
                .toList());
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), filtered);
    }
}
