package com.novacode.gmud.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class ControllerCrudContractTest {

    private static final List<String> CONTROLLERS = List.of(
            "AlocacaoProfissional", "Anexo", "AppUser", "AuditLog", "Cliente", "Contrato",
            "DecisaoExecutiva", "Epico", "Equipe", "EquipeMembro", "Integracao", "KanbanBoard",
            "KanbanCardComentario", "KanbanCard", "KanbanCardHistorico", "KanbanCardLabel",
            "KanbanCardLabelRel", "KanbanColuna", "MfaChallenge", "Permissao", "Projeto",
            "RegistroExterno", "RiscoProjeto", "Role", "RolePermissao", "Sincronizacao",
            "SobreposicaoEscopo", "Sprint", "Tarefa", "TarefaResponsavel", "TimerPausa",
            "TimerSessao", "Timesheet", "TimesheetItem", "UnidadeNegocio", "UserRole",
            "UserUnidadeNegocio");

    @Test
    void devePreservarStatusHttpDosEndpointsCrudDosControllers() throws Exception {
        for (String name : CONTROLLERS) {
            Fixture fixture = fixture(name);
            testarListagem(fixture);
            testarBusca(fixture);
            testarCriacao(fixture);
            testarAtualizacao(fixture);
            testarExclusao(fixture);
        }
    }

    private void testarListagem(Fixture fixture) throws Exception {
        Method endpoint = findEndpoint(fixture.controller.getClass(), GetMapping.class,
                method -> method.getParameterCount() > 0 && method.getParameterTypes()[0] == Pageable.class);
        if (endpoint == null) return;
        Object[] args = arguments(endpoint);
        Method serviceMethod = serviceMethod(fixture.service, "findAll", endpoint.getParameterTypes());
        if (serviceMethod == null) return;
        Page<?> resultPage = Page.empty((Pageable) args[0]);
        when(serviceMethod.invoke(fixture.service, args)).thenReturn(resultPage);

        ResponseEntity<?> response = (ResponseEntity<?>) endpoint.invoke(fixture.controller, args);

        assertThat(response.getStatusCode().value()).as(fixture.name + " GET collection").isEqualTo(200);
        assertThat(response.getBody()).isSameAs(resultPage);
    }

    private void testarBusca(Fixture fixture) throws Exception {
        Method endpoint = findEndpoint(fixture.controller.getClass(), GetMapping.class,
                method -> method.getParameterCount() > 0 && method.getParameterTypes()[0] != Pageable.class);
        if (endpoint == null) return;
        Object[] args = arguments(endpoint);
        Method serviceMethod = serviceMethod(fixture.service, "findById", endpoint.getParameterTypes());
        if (serviceMethod == null) return;
        Object result = mock(serviceMethod.getReturnType());
        when(serviceMethod.invoke(fixture.service, args)).thenReturn(result);

        ResponseEntity<?> response = (ResponseEntity<?>) endpoint.invoke(fixture.controller, args);

        assertThat(response.getStatusCode().value()).as(fixture.name + " GET by id").isEqualTo(200);
        assertThat(response.getBody()).isSameAs(result);
    }

    private void testarCriacao(Fixture fixture) throws Exception {
        Method endpoint = findEndpoint(fixture.controller.getClass(), PostMapping.class, method -> true);
        if (endpoint == null) return;
        Object[] args = arguments(endpoint);
        Method serviceMethod = serviceMethod(fixture.service, "create", endpoint.getParameterTypes());
        if (serviceMethod == null) return;
        Object result = mock(serviceMethod.getReturnType());
        when(serviceMethod.invoke(fixture.service, args)).thenReturn(result);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/test");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            ResponseEntity<?> response = (ResponseEntity<?>) endpoint.invoke(fixture.controller, args);
            assertThat(response.getStatusCode().value()).as(fixture.name + " POST").isEqualTo(201);
            assertThat(response.getBody()).isSameAs(result);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    private void testarAtualizacao(Fixture fixture) throws Exception {
        Method endpoint = findEndpoint(fixture.controller.getClass(), PutMapping.class, method -> true);
        if (endpoint == null) return;
        Object[] args = arguments(endpoint);
        Method serviceMethod = serviceMethod(fixture.service, "update", endpoint.getParameterTypes());
        if (serviceMethod == null) return;
        Object result = mock(serviceMethod.getReturnType());
        when(serviceMethod.invoke(fixture.service, args)).thenReturn(result);

        ResponseEntity<?> response = (ResponseEntity<?>) endpoint.invoke(fixture.controller, args);

        assertThat(response.getStatusCode().value()).as(fixture.name + " PUT").isEqualTo(200);
        assertThat(response.getBody()).isSameAs(result);
    }

    private void testarExclusao(Fixture fixture) throws Exception {
        Method endpoint = findEndpoint(fixture.controller.getClass(), DeleteMapping.class, method -> true);
        if (endpoint == null) return;
        Object[] args = arguments(endpoint);
        Method serviceMethod = serviceMethod(fixture.service, "delete", endpoint.getParameterTypes());
        if (serviceMethod == null) return;

        ResponseEntity<?> response = (ResponseEntity<?>) endpoint.invoke(fixture.controller, args);

        assertThat(response.getStatusCode().value()).as(fixture.name + " DELETE").isEqualTo(204);
        assertThat(response.getBody()).isNull();
    }

    private Method findEndpoint(Class<?> type, Class<?> annotationType,
            java.util.function.Predicate<Method> predicate) {
        for (Method method : type.getDeclaredMethods()) {
            if (method.isAnnotationPresent((Class) annotationType) && predicate.test(method)) return method;
        }
        return null;
    }

    private Method serviceMethod(Object service, String name, Class<?>[] parameterTypes) {
        try {
            return service.getClass().getInterfaces()[0].getMethod(name, parameterTypes);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private Object[] arguments(Method endpoint) throws Exception {
        Object[] args = new Object[endpoint.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            Class<?> type = endpoint.getParameterTypes()[i];
            if (type == Pageable.class) args[i] = PageRequest.of(0, 10);
            else if (type == UUID.class) args[i] = UUID.fromString("b9b87f7e-97e3-4cad-82b8-a98fd3d3cac1");
            else if (type == String.class || type == LocalDate.class) args[i] = null;
            else if (type == Integer.class || type == int.class) args[i] = 0;
            else if (type == Long.class || type == long.class) args[i] = 0L;
            else if (type == Double.class || type == double.class) args[i] = 0d;
            else if (type == Boolean.class || type == boolean.class) args[i] = false;
            else if (type.isEnum()) args[i] = type.getEnumConstants()[0];
            else if (type.isRecord()) args[i] = mock(type);
            else if (type.getEnclosingClass() != null && type.getEnclosingClass().isMemberClass()) {
                args[i] = type.getConstructor(UUID.class, UUID.class).newInstance(
                        UUID.fromString("b9b87f7e-97e3-4cad-82b8-a98fd3d3cac1"),
                        UUID.fromString("c21a919f-17e5-4ed1-bfc7-c0a0e252d751"));
            } else if (type.isPrimitive()) args[i] = type == int.class ? 0 : false;
            else args[i] = mock(type);
        }
        return args;
    }

    private Fixture fixture(String name) throws Exception {
        Class<?> type = Class.forName("com.novacode.gmud.controller." + name + "Controller");
        Constructor<?> constructor = type.getConstructors()[0];
        Object[] dependencies = new Object[constructor.getParameterCount()];
        Object service = null;
        for (int i = 0; i < dependencies.length; i++) {
            Class<?> dependencyType = constructor.getParameterTypes()[i];
            dependencies[i] = mock(dependencyType);
            if (dependencyType.getPackageName().endsWith(".service")) service = dependencies[i];
        }
        return new Fixture(name, constructor.newInstance(dependencies), service);
    }

    private record Fixture(String name, Object controller, Object service) {}
}
