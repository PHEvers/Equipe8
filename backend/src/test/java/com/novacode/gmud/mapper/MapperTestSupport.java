package com.novacode.gmud.mapper;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class MapperTestSupport {

    static final UUID SAMPLE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final OffsetDateTime SAMPLE_DATE_TIME =
            OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);

    private static final Map<String, String> ENUM_VALUES = Map.ofEntries(
            Map.entry("ContratoRequestDto.modeloCobranca", "TIME_MATERIAL"),
            Map.entry("KanbanBoardRequestDto.tipo", "TEAM"),
            Map.entry("KanbanColunaRequestDto.categoria", "TODO"),
            Map.entry("KanbanColunaRequestDto.tipoColuna", "TRABALHO"),
            Map.entry("ProjetoRequestDto.status", "PLANEJADO"),
            Map.entry("ProjetoRequestDto.prioridade", "MEDIA"),
            Map.entry("RiscoProjetoRequestDto.severidade", "MEDIA"),
            Map.entry("RiscoProjetoRequestDto.status", "ABERTO"),
            Map.entry("SincronizacaoRequestDto.status", "PENDENTE"),
            Map.entry("SobreposicaoEscopoRequestDto.status", "DETECTADA"),
            Map.entry("SprintRequestDto.status", "PLANEJADA"),
            Map.entry("TarefaRequestDto.status", "BACKLOG"),
            Map.entry("TarefaRequestDto.tipo", "TASK"),
            Map.entry("TarefaRequestDto.prioridade", "MEDIA"),
            Map.entry("TarefaResponsavelRequestDto.papelTarefa", "RESPONSAVEL"),
            Map.entry("TimerSessaoRequestDto.status", "RUNNING"),
            Map.entry("TimesheetItemRequestDto.atividade", "DEVELOPMENT"),
            Map.entry("TimesheetItemRequestDto.tipoJornada", "NORMAL"),
            Map.entry("TimesheetItemRequestDto.status", "PENDING"),
            Map.entry("TimesheetRequestDto.status", "DRAFT")
    );

    private MapperTestSupport() {
    }

    static <T> T populatedRecord(Class<T> recordType) {
        try {
            RecordComponent[] components = recordType.getRecordComponents();
            Class<?>[] paramTypes = new Class<?>[components.length];
            Object[] args = new Object[components.length];
            for (int i = 0; i < components.length; i++) {
                paramTypes[i] = components[i].getType();
                args[i] = sampleValue(recordType.getSimpleName() + "." + components[i].getName(),
                        components[i].getName(), components[i].getType());
            }
            Constructor<T> ctor = recordType.getDeclaredConstructor(paramTypes);
            return ctor.newInstance(args);
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao criar record " + recordType.getSimpleName(), ex);
        }
    }

    static <T> T nullRecord(Class<T> recordType) {
        try {
            RecordComponent[] components = recordType.getRecordComponents();
            Class<?>[] paramTypes = new Class<?>[components.length];
            Object[] args = new Object[components.length];
            for (int i = 0; i < components.length; i++) {
                paramTypes[i] = components[i].getType();
                args[i] = null;
            }
            Constructor<T> ctor = recordType.getDeclaredConstructor(paramTypes);
            return ctor.newInstance(args);
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao criar record nulo " + recordType.getSimpleName(), ex);
        }
    }

    static <T> T emptyModel(Class<T> modelType) {
        try {
            T instance = modelType.getDeclaredConstructor().newInstance();
            for (PropertyDescriptor pd : Introspector.getBeanInfo(modelType, Object.class).getPropertyDescriptors()) {
                Method setter = pd.getWriteMethod();
                if (setter == null || setter.getParameterTypes()[0].isPrimitive()) {
                    continue;
                }
                setter.invoke(instance, new Object[]{null});
            }
            return instance;
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao zerar model " + modelType.getSimpleName(), ex);
        }
    }

    static void invokeProtectedNullGuards(Object mapper) {
        try {
            for (Method method : mapper.getClass().getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isProtected(method.getModifiers())) {
                    continue;
                }
                Class<?>[] paramTypes = method.getParameterTypes();
                Object[] args = new Object[paramTypes.length];
                for (int i = 0; i < paramTypes.length; i++) {
                    if (i > 0 && !paramTypes[i].isInterface() && !paramTypes[i].isPrimitive()) {
                        args[i] = paramTypes[i].getDeclaredConstructor().newInstance();
                    }
                }
                Object result = method.invoke(mapper, args);
                if (method.getReturnType() != void.class) {
                    org.assertj.core.api.Assertions.assertThat(result).isNull();
                }
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao validar guardas protegidos de " + mapper.getClass().getSimpleName(), ex);
        }
    }

    static <T> T populatedModel(Class<T> modelType) {
        try {
            T instance = modelType.getDeclaredConstructor().newInstance();
            for (PropertyDescriptor pd : Introspector.getBeanInfo(modelType, Object.class).getPropertyDescriptors()) {
                Method setter = pd.getWriteMethod();
                if (setter == null) {
                    continue;
                }
                Class<?> paramType = setter.getParameterTypes()[0];
                Object value = sampleModelPropertyValue(pd.getName(), paramType);
                if (value != null) {
                    setter.invoke(instance, value);
                }
            }
            return instance;
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao popular model " + modelType.getSimpleName(), ex);
        }
    }

    private static Object sampleModelPropertyValue(String propName, Class<?> type) throws Exception {
        if (type == UUID.class) return SAMPLE_ID;
        if (type == String.class) return "valor";
        if (type == Boolean.class || type == boolean.class) return Boolean.TRUE;
        if (type == Integer.class || type == int.class) return 1;
        if (type == Long.class || type == long.class) return 10L;
        if (type == BigDecimal.class) return BigDecimal.ONE;
        if (type == LocalDate.class) return LocalDate.of(2026, 6, 1);
        if (type == LocalTime.class) return LocalTime.of(9, 0);
        if (type == OffsetDateTime.class) return SAMPLE_DATE_TIME;
        if (type.isEnum()) return type.getEnumConstants()[0];
        if (List.class.isAssignableFrom(type)) return new ArrayList<>();
        if (Set.class.isAssignableFrom(type)) return new LinkedHashSet<>();
        if (!type.isInterface() && !type.isPrimitive() && type.getPackageName().startsWith("com.novacode.gmud.model")) {
            Object nested = type.getDeclaredConstructor().newInstance();
            for (PropertyDescriptor pd : Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()) {
                if ("id".equals(pd.getName()) && pd.getWriteMethod() != null
                        && pd.getWriteMethod().getParameterTypes()[0] == UUID.class) {
                    pd.getWriteMethod().invoke(nested, SAMPLE_ID);
                }
            }
            return nested;
        }
        return null;
    }

    private static Object sampleValue(String key, String name, Class<?> type) {
        if (type == String.class && ENUM_VALUES.containsKey(key)) {
            return ENUM_VALUES.get(key);
        }
        if (type == UUID.class) return SAMPLE_ID;
        if (type == String.class) {
            if ("email".equalsIgnoreCase(name)) return "usuario@gmud.local";
            if ("moeda".equalsIgnoreCase(name)) return "BRL";
            return "valor";
        }
        if (type == Boolean.class || type == boolean.class) return Boolean.TRUE;
        if (type == Integer.class || type == int.class) return 1;
        if (type == Long.class || type == long.class) return 10L;
        if (type == BigDecimal.class) return BigDecimal.ONE;
        if (type == LocalDate.class) return LocalDate.of(2026, 6, 1);
        if (type == LocalTime.class) return LocalTime.of(9, 0);
        if (type == OffsetDateTime.class) return SAMPLE_DATE_TIME;
        if (Set.class.isAssignableFrom(type)) return Set.of();
        return null;
    }

    static void assertResponseMatchesModel(Object model, Object response) {
        try {
            for (RecordComponent rc : response.getClass().getRecordComponents()) {
                Object actual = rc.getAccessor().invoke(response);
                String name = rc.getName();
                if (name.endsWith("Id")) {
                    String nestedProp = name.substring(0, name.length() - 2);
                    PropertyDescriptor nestedPd = findProperty(model.getClass(), nestedProp);
                    if (nestedPd != null && nestedPd.getReadMethod() != null) {
                        Object nested = nestedPd.getReadMethod().invoke(model);
                        Object expectedId = nested == null ? null : readId(nested);
                        org.assertj.core.api.Assertions.assertThat(actual)
                                .as("%s.%s", response.getClass().getSimpleName(), name)
                                .isEqualTo(expectedId);
                        continue;
                    }
                }
                PropertyDescriptor pd = findProperty(model.getClass(), name);
                if (pd != null && pd.getReadMethod() != null) {
                    Object modelVal = pd.getReadMethod().invoke(model);
                    Object expected = modelVal instanceof Enum<?> e ? e.name() : modelVal;
                    if (actual instanceof UUID && modelVal != null && !(modelVal instanceof UUID)) {
                        expected = readId(modelVal);
                    }
                    if (expected != null && actual != null && !(expected instanceof Set<?>)) {
                        org.assertj.core.api.Assertions.assertThat(actual)
                                .as("%s.%s", response.getClass().getSimpleName(), name)
                                .isEqualTo(expected);
                    } else if (expected == null) {
                        org.assertj.core.api.Assertions.assertThat(actual)
                                .as("%s.%s", response.getClass().getSimpleName(), name)
                                .isNull();
                    }
                }
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao validar response " + response.getClass().getSimpleName(), ex);
        }
    }

    static void assertModelMatchesRequest(Object request, Object model) {
        try {
            for (RecordComponent rc : request.getClass().getRecordComponents()) {
                Object reqVal = rc.getAccessor().invoke(request);
                if (reqVal == null) {
                    continue;
                }
                String name = rc.getName();
                if (name.endsWith("Id")) {
                    String nestedProp = name.substring(0, name.length() - 2);
                    PropertyDescriptor nestedPd = findProperty(model.getClass(), nestedProp);
                    if (nestedPd != null && nestedPd.getReadMethod() != null) {
                        Object nested = nestedPd.getReadMethod().invoke(model);
                        Object actualId = nested == null ? null : readId(nested);
                        org.assertj.core.api.Assertions.assertThat(actualId)
                                .as("%s.%s", model.getClass().getSimpleName(), nestedProp)
                                .isEqualTo(reqVal);
                        continue;
                    }
                }
                PropertyDescriptor pd = findProperty(model.getClass(), name);
                if (pd != null && pd.getReadMethod() != null) {
                    Object actual = pd.getReadMethod().invoke(model);
                    if (reqVal instanceof UUID && actual != null && !(actual instanceof UUID)) {
                        actual = readId(actual);
                    }
                    if (actual instanceof Enum<?> e) {
                        org.assertj.core.api.Assertions.assertThat(e.name()).isEqualTo(reqVal);
                    } else {
                        org.assertj.core.api.Assertions.assertThat(actual)
                                .as("%s.%s", model.getClass().getSimpleName(), name)
                                .isEqualTo(reqVal);
                    }
                }
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao validar model " + model.getClass().getSimpleName(), ex);
        }
    }

    private static PropertyDescriptor findProperty(Class<?> type, String name) throws Exception {
        for (PropertyDescriptor pd : Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()) {
            if (name.equals(pd.getName())) {
                return pd;
            }
        }
        return null;
    }

    private static Object readId(Object entity) throws Exception {
        PropertyDescriptor idPd = findProperty(entity.getClass(), "id");
        return idPd != null && idPd.getReadMethod() != null ? idPd.getReadMethod().invoke(entity) : null;
    }
}
