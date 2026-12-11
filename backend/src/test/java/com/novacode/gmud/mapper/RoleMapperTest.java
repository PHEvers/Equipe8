package com.novacode.gmud.mapper;

import static com.novacode.gmud.mapper.MapperTestSupport.assertModelMatchesRequest;
import static com.novacode.gmud.mapper.MapperTestSupport.assertResponseMatchesModel;
import static com.novacode.gmud.mapper.MapperTestSupport.emptyModel;
import static com.novacode.gmud.mapper.MapperTestSupport.invokeProtectedNullGuards;
import static com.novacode.gmud.mapper.MapperTestSupport.nullRecord;
import static com.novacode.gmud.mapper.MapperTestSupport.populatedModel;
import static com.novacode.gmud.mapper.MapperTestSupport.populatedRecord;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.novacode.gmud.dto.request.RoleRequestDto;
import com.novacode.gmud.dto.response.RoleResponseDto;
import com.novacode.gmud.model.Role;

class RoleMapperTest {

    private final RoleMapper mapper = Mappers.getMapper(RoleMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Role target = new Role();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear RoleRequestDto completo e com campos nulos para Role")
    void deveMapearRequestParaModel() {
        // Arrange
        RoleRequestDto completo = populatedRecord(RoleRequestDto.class);
        RoleRequestDto nulo = nullRecord(RoleRequestDto.class);

        // Stub

        // Act
        Role modelCompleto = mapper.toModel(completo);
        Role modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Role vazio e populado para RoleResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Role vazio = emptyModel(Role.class);
        Role populado = populatedModel(Role.class);

        // Stub

        // Act
        RoleResponseDto responseVazio = mapper.toResponse(vazio);
        RoleResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Role vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        RoleRequestDto completo = populatedRecord(RoleRequestDto.class);
        RoleRequestDto nulo = nullRecord(RoleRequestDto.class);
        Role targetVazio = emptyModel(Role.class);
        Role targetPopulado = populatedModel(Role.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}