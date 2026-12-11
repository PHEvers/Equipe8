package com.novacode.gmud.service;

import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.function.Function;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import org.mockito.stubbing.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor.SpecificationFluentQuery;

final class ServiceTestSupport {

    private ServiceTestSupport() {
    }

    @SuppressWarnings("unchecked")
    static <T> Answer<Page<T>> executePredicateAndPage(Pageable pageable) {
        return invocation -> {
            PredicateSpecification<T> filtros = invocation.getArgument(0);
            Function<SpecificationFluentQuery<T>, Page<T>> queryFn = invocation.getArgument(1);
            From<?, T> from = mock(From.class, RETURNS_DEEP_STUBS);
            CriteriaBuilder builder = mock(CriteriaBuilder.class);
            filtros.toPredicate(from, builder);
            SpecificationFluentQuery<T> fetchable = mock(SpecificationFluentQuery.class);
            when(fetchable.page(pageable)).thenReturn(Page.empty(pageable));
            return queryFn.apply(fetchable);
        };
    }
}
