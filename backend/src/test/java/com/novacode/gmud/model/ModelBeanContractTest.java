package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class ModelBeanContractTest {

    private static final UUID FIXED_ID = UUID.fromString("36bb2cd6-99ab-49d2-b7e0-97bd8f20b816");
    private static final OffsetDateTime FIXED_DATE_TIME = OffsetDateTime.of(
            2026, 6, 1, 12, 30, 0, 0, ZoneOffset.UTC);

    private static final List<Class<?>> MODEL_TYPES = List.of(
            AlocacaoProfissional.class, Anexo.class, AppUser.class, AuditLog.class,
            Cliente.class, Contrato.class, DecisaoExecutiva.class, Epico.class,
            Equipe.class, EquipeMembro.class, Integracao.class, KanbanBoard.class,
            KanbanCard.class, KanbanCardComentario.class, KanbanCardHistorico.class,
            KanbanCardLabel.class, KanbanCardLabelRel.class, KanbanColuna.class,
            MfaChallenge.class, Permissao.class, Projeto.class, RegistroExterno.class,
            RiscoProjeto.class, Role.class, RolePermissao.class, Sincronizacao.class,
            SobreposicaoEscopo.class, Sprint.class, Tarefa.class, TarefaResponsavel.class,
            TimerPausa.class, TimerSessao.class, Timesheet.class, TimesheetItem.class,
            UnidadeNegocio.class, UserRole.class, UserUnidadeNegocio.class,
            UserRole.UserRoleId.class, UserUnidadeNegocio.UserUnidadeNegocioId.class);

    @Test
    void devePreservarValoresEmTodasAsPropriedadesDosModelos() throws Exception {
        for (Class<?> modelType : MODEL_TYPES) {
            Object model = instantiate(modelType);
            for (PropertyDescriptor property : Introspector.getBeanInfo(modelType, Object.class)
                    .getPropertyDescriptors()) {
                Method getter = property.getReadMethod();
                Method setter = property.getWriteMethod();
                if (getter == null || setter == null) {
                    continue;
                }

                Object expected = sampleValue(setter.getParameterTypes()[0]);
                setter.invoke(model, expected);
                assertThat(getter.invoke(model))
                        .as("%s.%s deve retornar o valor atribuído", modelType.getSimpleName(), property.getName())
                        .isEqualTo(expected);
            }
        }
    }

    @Test
    void deveManterIgualdadeEHashCodeBaseadosNaChaveDoModelo() throws Exception {
        for (Class<?> modelType : MODEL_TYPES) {
            PropertyDescriptor idProperty = findProperty(modelType, "id");
            if (idProperty == null || idProperty.getWriteMethod() == null || idProperty.getReadMethod() == null) {
                continue;
            }

            Object first = instantiate(modelType);
            Object second = instantiate(modelType);
            Object third = instantiate(modelType);
            Object id = sampleValue(idProperty.getWriteMethod().getParameterTypes()[0]);
            idProperty.getWriteMethod().invoke(first, id);
            idProperty.getWriteMethod().invoke(second, id);
            idProperty.getWriteMethod().invoke(third,
                    differentSampleValue(idProperty.getWriteMethod().getParameterTypes()[0]));

            assertThat(first).isEqualTo(first);
            assertThat(first).as("%s com a mesma chave deve ser igual", modelType.getSimpleName()).isEqualTo(second);
            assertThat(first.hashCode()).isEqualTo(second.hashCode());
            assertThat(first).as("%s com chaves distintas deve ser diferente", modelType.getSimpleName())
                    .isNotEqualTo(third);
            assertThat(first).isNotEqualTo(null);
            assertThat(first).isNotEqualTo(new Object());
        }
    }

    @Test
    void deveInicializarPropriedadesNosConstrutoresComArgumentosDosModelos() throws Exception {
        for (Class<?> modelType : MODEL_TYPES) {
            for (Constructor<?> constructor : modelType.getDeclaredConstructors()) {
                if (constructor.getParameterCount() == 0) continue;
                Object[] args = new Object[constructor.getParameterCount()];
                for (int index = 0; index < args.length; index++) {
                    args[index] = sampleValue(constructor.getParameterTypes()[index]);
                }
                Object model = constructor.newInstance(args);
                assertThat(model).as("%s deve aceitar seu construtor", modelType.getSimpleName()).isNotNull();
                for (int index = 0; index < args.length; index++) {
                    PropertyDescriptor property = findProperty(modelType, constructor.getParameters()[index].getName());
                    if (property != null && property.getReadMethod() != null) {
                        assertThat(property.getReadMethod().invoke(model))
                                .as("%s.%s deve refletir o valor do construtor", modelType.getSimpleName(), property.getName())
                                .isEqualTo(args[index]);
                    }
                }
            }
        }
    }

    private PropertyDescriptor findProperty(Class<?> type, String name) throws Exception {
        for (PropertyDescriptor property : Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()) {
            if (name.equals(property.getName())) {
                return property;
            }
        }
        return null;
    }

    private Object instantiate(Class<?> type) throws Exception {
        Constructor<?> constructor = type.getDeclaredConstructor();
        return constructor.newInstance();
    }

    private Object sampleValue(Class<?> type) throws Exception {
        if (type == String.class) return "regression-value";
        if (type == UUID.class) return FIXED_ID;
        if (type == Boolean.class || type == boolean.class) return true;
        if (type == Integer.class || type == int.class) return 17;
        if (type == Long.class || type == long.class) return 29L;
        if (type == Double.class || type == double.class) return 2.5d;
        if (type == BigDecimal.class) return new BigDecimal("12.50");
        if (type == LocalDate.class) return LocalDate.parse("2026-06-01");
        if (type == LocalTime.class) return LocalTime.parse("12:30:00");
        if (type == LocalDateTime.class) return FIXED_DATE_TIME.toLocalDateTime();
        if (type == OffsetDateTime.class) return FIXED_DATE_TIME;
        if (type == Instant.class) return FIXED_DATE_TIME.toInstant();
        if (type.isEnum()) return type.getEnumConstants()[0];
        if (List.class.isAssignableFrom(type)) return new ArrayList<>();
        if (Set.class.isAssignableFrom(type)) return new LinkedHashSet<>();
        if (Map.class.isAssignableFrom(type)) return new LinkedHashMap<>();
        if (type.isArray()) return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
        if (!type.isInterface() && !type.isPrimitive() && !type.getName().startsWith("java.")) {
            return instantiate(type);
        }
        return null;
    }

    private Object differentSampleValue(Class<?> type) throws Exception {
        if (type == UUID.class) return UUID.fromString("a5b1f01c-7c98-4fbc-9aa5-2fc2546394d8");
        if (type == String.class) return "different-regression-value";
        if (type == Boolean.class || type == boolean.class) return false;
        if (type == Integer.class || type == int.class) return 18;
        if (type == Long.class || type == long.class) return 30L;
        if (type == Double.class || type == double.class) return 3.5d;
        if (type == BigDecimal.class) return new BigDecimal("13.50");
        if (!type.isInterface() && !type.isPrimitive() && !type.getName().startsWith("java.")) {
            Object value = instantiate(type);
            for (PropertyDescriptor property : Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()) {
                Method setter = property.getWriteMethod();
                if (setter == null) continue;
                Class<?> propertyType = setter.getParameterTypes()[0];
                if (propertyType == UUID.class || propertyType == String.class) {
                    setter.invoke(value, differentSampleValue(propertyType));
                }
            }
            return value;
        }
        return sampleValue(type);
    }
}
