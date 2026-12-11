package com.jobportal.util;

import java.util.Set;
import java.util.TreeSet;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.jobportal.exception.BusinessRuleException;

public final class PageRequests {

    public static final int MAX_SIZE = 50;

    private PageRequests() {
    }

    public static Pageable of(int page, int size, String sortBy, String direction, Set<String> allowedSortFields) {
        if (page < 0) {
            throw new BusinessRuleException("Page index cannot be negative");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new BusinessRuleException("Page size must be between 1 and " + MAX_SIZE);
        }
        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new BusinessRuleException(
                    "Cannot sort by '" + sortBy + "'. Allowed fields: " + new TreeSet<>(allowedSortFields));
        }

        Sort.Direction dir;
        if ("asc".equalsIgnoreCase(direction)) {
            dir = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(direction)) {
            dir = Sort.Direction.DESC;
        } else {
            throw new BusinessRuleException("Sort direction must be 'asc' or 'desc'");
        }

        // id as a tie-breaker keeps page boundaries stable when sort values repeat
        Sort sort = Sort.by(dir, sortBy).and(Sort.by(Sort.Direction.DESC, "id"));
        return PageRequest.of(page, size, sort);
    }
}