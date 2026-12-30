package io.slippersswitcher.domain.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

final class ModelValidation {
    private ModelValidation() {
    }

    static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    static <T> void requireUniqueIds(List<T> items, Function<T, String> id, String field) {
        Set<String> seen = new HashSet<>();
        for (T item : items) {
            if (!seen.add(id.apply(item))) {
                throw new IllegalArgumentException(field + " must be unique");
            }
        }
    }
}
