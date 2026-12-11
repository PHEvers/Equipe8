package com.novacode.gmud.controller;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import com.novacode.gmud.exception.GlobalExceptionHandler;

import tools.jackson.databind.json.JsonMapper;

final class ControllerMockMvcSupport {

    static final UUID SAMPLE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    static final UUID SECOND_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final OffsetDateTime SAMPLE_OFFSET_DATE_TIME =
            OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private ControllerMockMvcSupport() {
    }

    static MockMvc standaloneMockMvc(Object controller) {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        messageSource.setFallbackToSystemLocale(false);

        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        localeResolver.setDefaultLocale(Locale.of("pt", "BR"));

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        return MockMvcBuilders
                .standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler(messageSource))
                .setLocaleResolver(localeResolver)
                .setValidator(validator)
                .build();
    }

    static String toJson(Object value) {
        return JSON_MAPPER.writeValueAsString(value);
    }

    static <T> T sampleRecord(Class<T> recordType) {
        try {
            RecordComponent[] components = recordType.getRecordComponents();
            Class<?>[] paramTypes = new Class<?>[components.length];
            Object[] args = new Object[components.length];
            for (int i = 0; i < components.length; i++) {
                paramTypes[i] = components[i].getType();
                args[i] = sampleValue(components[i].getName(), components[i].getType());
            }
            Constructor<T> constructor = recordType.getDeclaredConstructor(paramTypes);
            return constructor.newInstance(args);
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao instanciar record " + recordType.getSimpleName(), ex);
        }
    }

    private static Object sampleValue(String name, Class<?> type) {
        if (type == UUID.class) {
            return name.toLowerCase(Locale.ROOT).contains("role")
                    || name.toLowerCase(Locale.ROOT).contains("permissao")
                    || name.toLowerCase(Locale.ROOT).contains("unidade")
                    ? SECOND_ID : SAMPLE_ID;
        }
        if (type == String.class) {
            if ("email".equalsIgnoreCase(name)) return "usuario@gmud.local";
            if ("moeda".equalsIgnoreCase(name)) return "BRL";
            if ("cor".equalsIgnoreCase(name)) return "#112233";
            return "valor-valido";
        }
        if (type == Boolean.class || type == boolean.class) return Boolean.TRUE;
        if (type == Integer.class || type == int.class) return 1;
        if (type == Long.class || type == long.class) return 10L;
        if (type == BigDecimal.class) return BigDecimal.ONE;
        if (type == LocalDate.class) return LocalDate.of(2026, 6, 1);
        if (type == LocalTime.class) return LocalTime.of(9, 0);
        if (type == OffsetDateTime.class) return SAMPLE_OFFSET_DATE_TIME;
        if (type == Instant.class) return SAMPLE_OFFSET_DATE_TIME.toInstant();
        if (Set.class.isAssignableFrom(type)) return Set.of();
        return null;
    }
}
