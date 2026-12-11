package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

class ServiceListContractTest {

    private static final List<String> SERVICES = List.of(
            "AlocacaoProfissional", "Anexo", "AppUser", "Cliente", "Contrato",
            "DecisaoExecutiva", "Epico", "EquipeMembro", "Equipe", "Integracao",
            "KanbanBoard", "KanbanCardComentario", "KanbanCardHistorico", "KanbanCardLabelRel",
            "KanbanCardLabel", "KanbanCard", "KanbanColuna", "MfaChallenge", "Permissao", "Projeto",
            "RegistroExterno", "RiscoProjeto", "Role", "RolePermissao", "Sincronizacao", "SobreposicaoEscopo",
            "Sprint", "TarefaResponsavel", "Tarefa", "TimerPausa", "TimerSessao",
            "TimesheetItem", "Timesheet", "UnidadeNegocio", "UserRole", "UserUnidadeNegocio");
    private static final List<String> BASIC_CRUD_SERVICES = List.of(
            "AlocacaoProfissional", "AppUser", "Cliente", "Epico", "Equipe", "EquipeMembro", "KanbanCard", "KanbanCardComentario",
            "KanbanCardLabel", "KanbanCardLabelRel", "KanbanColuna", "MfaChallenge", "Permissao", "Projeto",
            "RegistroExterno", "Role", "RolePermissao", "Sprint", "TarefaResponsavel", "TimerSessao",
            "UnidadeNegocio", "UserRole", "UserUnidadeNegocio");

    @Test
    void deveRetornarPaginaMapeadaNosServicosComListagemPadrao() throws Exception {
        Pageable pageable = PageRequest.of(0, 5);

        for (String serviceName : SERVICES) {
            Class<?> serviceType = Class.forName("com.novacode.gmud.service." + serviceName + "ServiceImpl");
            Constructor<?> constructor = serviceType.getConstructors()[0];
            Object[] dependencies = new Object[constructor.getParameterCount()];
            Object repository = null;
            Object mapper = null;
            for (int i = 0; i < dependencies.length; i++) {
                Class<?> dependencyType = constructor.getParameterTypes()[i];
                dependencies[i] = mock(dependencyType);
                if (dependencyType.getPackageName().endsWith(".repository")) repository = dependencies[i];
                if (dependencyType.getPackageName().endsWith(".mapper")) mapper = dependencies[i];
            }
            assertThat(repository).as("%s deve receber um repositório", serviceName).isNotNull();
            assertThat(mapper).as("%s deve receber um mapper", serviceName).isNotNull();

            Method listMethod = serviceType.getMethod("findAll", Pageable.class);
            Method mapMethod = mapperMethod(mapper, "toResponse");
            Object model = mock(mapMethod.getParameterTypes()[0]);
            Object response = mock(mapMethod.getReturnType());
            when(mapMethod.invoke(mapper, model)).thenReturn(response);

            Method repositoryList = repository.getClass().getInterfaces()[0].getMethod("findAll", Pageable.class);
            Page<?> page = new PageImpl<>(List.of(model), pageable, 1);
            when(repositoryList.invoke(repository, pageable)).thenReturn(page);

            Object service = constructor.newInstance(dependencies);
            @SuppressWarnings("unchecked")
            Page<Object> result = (Page<Object>) listMethod.invoke(service, pageable);

            assertThat(result.getTotalElements()).as("%s deve preservar o total", serviceName).isEqualTo(1);
            assertThat(result.getContent()).as("%s deve converter os itens", serviceName).containsExactly(response);
        }
    }

    @Test
    void deveSinalizarRegistroAusenteNaBuscaPorIdDosServicos() throws Exception {
        for (String serviceName : SERVICES) {
            Object[] fixture = dependencies(serviceName);
            Object service = fixture[0];
            Object repository = fixture[1];
            Method serviceFind = service.getClass().getMethod("findById", identifierType(service));
            Object id = identifier(serviceFind.getParameterTypes()[0]);
            Method findById = repositoryFindById(repository, id.getClass());
            when(findById.invoke(repository, id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> serviceFind.invoke(service, id))
                    .as("%s deve rejeitar ID inexistente", serviceName)
                    .hasCauseInstanceOf(com.novacode.gmud.exception.RegistroNaoEncontradoException.class);
        }
    }

    @Test
    void deveRetornarRegistroMapeadoQuandoIdExistir() throws Exception {
        for (String serviceName : SERVICES) {
            Object[] fixture = dependencies(serviceName);
            Object service = fixture[0];
            Object repository = fixture[1];
            Object mapper = fixture[2];
            Class<?> idType = identifierType(service);
            Object id = identifier(idType);
            Method mapMethod = mapperMethod(mapper, "toResponse");
            Object model = mock(mapMethod.getParameterTypes()[0]);
            Object response = mock(mapMethod.getReturnType());
            when(mapMethod.invoke(mapper, model)).thenReturn(response);
            when(repositoryFindById(repository, model.getClass()).invoke(repository, id))
                    .thenReturn(Optional.of(model));

            Object result = service.getClass().getMethod("findById", idType).invoke(service, id);

            assertThat(result).as("%s deve mapear o registro encontrado", serviceName).isSameAs(response);
        }
    }

    @Test
    void deveCriarRegistroMapeadoNosServicosCrudBasicos() throws Exception {
        for (String serviceName : BASIC_CRUD_SERVICES) {
            Object[] fixture = dependencies(serviceName);
            Object service = fixture[0];
            Object repository = fixture[1];
            Object mapper = fixture[2];
            Method create = null;
            for (Method method : service.getClass().getMethods()) {
                if (method.getName().equals("create") && method.getParameterCount() == 1) {
                    create = method;
                    break;
                }
            }
            assertThat(create).as("%s deve expor criação", serviceName).isNotNull();
            Object request = mock(create.getParameterTypes()[0]);
            Method toModel = mapper.getClass().getInterfaces()[0].getMethod("toModel", create.getParameterTypes()[0]);
            Object model = mock(toModel.getReturnType());
            Method toResponse = mapperMethod(mapper, "toResponse");
            Object response = mock(toResponse.getReturnType());
            when(toModel.invoke(mapper, request)).thenReturn(model);
            when(toResponse.invoke(mapper, model)).thenReturn(response);

            Method save = repository.getClass().getInterfaces()[0].getMethod("save", Object.class);
            when(save.invoke(repository, model)).thenReturn(model);
            Object result = create.invoke(service, request);

            assertThat(result).as("%s deve retornar a representação criada", serviceName).isSameAs(response);
        }
    }

    @Test
    void deveAtualizarRegistroExistenteNosServicosCrudBasicos() throws Exception {
        for (String serviceName : BASIC_CRUD_SERVICES) {
            Object[] fixture = dependencies(serviceName);
            Object service = fixture[0];
            Object repository = fixture[1];
            Object mapper = fixture[2];
            Method update = null;
            for (Method method : service.getClass().getMethods()) {
                if (method.getName().equals("update") && method.getParameterCount() == 2) {
                    update = method;
                    break;
                }
            }
            assertThat(update).as("%s deve expor atualização", serviceName).isNotNull();
            Class<?> idType = update.getParameterTypes()[0];
            Object id = identifier(idType);
            Object request = mock(update.getParameterTypes()[1]);
            Method toResponse = mapperMethod(mapper, "toResponse");
            Object model = mock(toResponse.getParameterTypes()[0]);
            Object response = mock(toResponse.getReturnType());
            when(repositoryFindById(repository, idType).invoke(repository, id)).thenReturn(Optional.of(model));
            when(toResponse.invoke(mapper, model)).thenReturn(response);
            Method save = repository.getClass().getInterfaces()[0].getMethod("save", Object.class);
            when(save.invoke(repository, model)).thenReturn(model);

            Object result = update.invoke(service, id, request);

            assertThat(result).as("%s deve retornar a representação atualizada", serviceName)
                    .isSameAs(response);
        }
    }

    @Test
    void deveMontarFiltrosQuandoOsParametrosSaoInformados() throws Exception {
        Pageable pageable = PageRequest.of(0, 5);
        for (String serviceName : SERVICES) {
            Object[] fixture = dependencies(serviceName);
            Object service = fixture[0];
            Object repository = fixture[1];
            Method filteredList = null;
            for (Method method : service.getClass().getMethods()) {
                if (method.getName().equals("findAll") && method.getParameterCount() > 1
                        && method.getParameterTypes()[0] == Pageable.class && !method.isBridge()) {
                    filteredList = method;
                    break;
                }
            }
            if (filteredList == null) continue;

            Method findBy = null;
            for (Method method : repository.getClass().getInterfaces()[0].getMethods()) {
                if (method.getName().equals("findBy") && method.getParameterCount() == 2
                        && method.getParameterTypes()[0] == PredicateSpecification.class) {
                    findBy = method;
                    break;
                }
            }
            assertThat(findBy).as("%s deve suportar filtros", serviceName).isNotNull();
            Object[] args = new Object[filteredList.getParameterCount()];
            args[0] = pageable;
            for (int i = 1; i < args.length; i++) args[i] = filterValue(filteredList.getParameterTypes()[i]);
            when(findBy.invoke(repository, org.mockito.ArgumentMatchers.any(PredicateSpecification.class),
                    org.mockito.ArgumentMatchers.any()))
                    .thenAnswer(ServiceTestSupport.executePredicateAndPage(pageable));

            @SuppressWarnings("unchecked")
            Page<Object> result = (Page<Object>) filteredList.invoke(service, args);
            assertThat(result).as("%s deve retornar a página filtrada", serviceName).isEmpty();

            Object[] nullArgs = new Object[filteredList.getParameterCount()];
            nullArgs[0] = pageable;
            @SuppressWarnings("unchecked")
            Page<Object> nullResult = (Page<Object>) filteredList.invoke(service, nullArgs);
            assertThat(nullResult).as("%s deve aceitar filtros nulos", serviceName).isEmpty();

            Object[] blankArgs = new Object[filteredList.getParameterCount()];
            blankArgs[0] = pageable;
            for (int i = 1; i < blankArgs.length; i++) {
                if (filteredList.getParameterTypes()[i] == String.class) {
                    blankArgs[i] = "   ";
                }
            }
            @SuppressWarnings("unchecked")
            Page<Object> blankResult = (Page<Object>) filteredList.invoke(service, blankArgs);
            assertThat(blankResult).as("%s deve ignorar filtros textuais em branco", serviceName).isEmpty();
        }
    }

    @Test
    void deveExcluirRegistroExistenteNosServicos() throws Exception {
        for (String serviceName : SERVICES) {
            Object[] fixture = dependencies(serviceName);
            Object service = fixture[0];
            Object repository = fixture[1];
            Object mapper = fixture[2];
            Class<?> idType = identifierType(service);
            Object id = identifier(idType);
            Method mapMethod = mapperMethod(mapper, "toResponse");
            Object model = mock(mapMethod.getParameterTypes()[0]);
            Method findById = repositoryFindById(repository, id.getClass());
            when(findById.invoke(repository, id)).thenReturn(Optional.of(model));

            service.getClass().getMethod("delete", idType).invoke(service, id);
        }
    }

    private Object[] dependencies(String serviceName) throws Exception {
        Class<?> serviceType = Class.forName("com.novacode.gmud.service." + serviceName + "ServiceImpl");
        Constructor<?> constructor = serviceType.getConstructors()[0];
        Object[] mocks = new Object[constructor.getParameterCount()];
        Object repository = null;
        Object mapper = null;
        for (int i = 0; i < mocks.length; i++) {
            Class<?> dependencyType = constructor.getParameterTypes()[i];
            mocks[i] = mock(dependencyType);
            if (dependencyType.getPackageName().endsWith(".repository")) repository = mocks[i];
            if (dependencyType.getPackageName().endsWith(".mapper")) mapper = mocks[i];
        }
        return new Object[]{constructor.newInstance(mocks), repository, mapper};
    }

    private Method mapperMethod(Object mapper, String methodName) {
        for (Method method : mapper.getClass().getInterfaces()[0].getMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == 1) return method;
        }
        throw new IllegalStateException("Mapper sem método " + methodName);
    }

    private Object filterValue(Class<?> type) {
        if (type == String.class) return " filtro ";
        if (type == UUID.class) return UUID.fromString("b9b87f7e-97e3-4cad-82b8-a98fd3d3cac1");
        if (type == Boolean.class || type == boolean.class) return true;
        if (type == Integer.class || type == int.class) return 5;
        if (type == Long.class || type == long.class) return 5L;
        if (type == LocalDate.class) return LocalDate.parse("2026-06-01");
        if (type == Instant.class) return Instant.parse("2026-06-01T12:00:00Z");
        if (type.isEnum()) return type.getEnumConstants()[0];
        return null;
    }

    private Class<?> identifierType(Object service) {
        for (Method method : service.getClass().getMethods()) {
            if (method.getName().equals("findById") && method.getParameterCount() == 1 && !method.isBridge()) {
                return method.getParameterTypes()[0];
            }
        }
        throw new IllegalStateException("Serviço sem findById: " + service.getClass());
    }

    private Object identifier(Class<?> type) throws Exception {
        UUID value = UUID.fromString("b9b87f7e-97e3-4cad-82b8-a98fd3d3cac1");
        if (type == UUID.class) return value;
        return type.getConstructor(UUID.class, UUID.class).newInstance(value, value);
    }

    private Method repositoryFindById(Object repository, Class<?> idType) {
        for (Method method : repository.getClass().getInterfaces()[0].getMethods()) {
            if (method.getName().equals("findById") && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(idType)) return method;
        }
        throw new IllegalStateException("Repositório sem findById compatível com " + idType);
    }
}
