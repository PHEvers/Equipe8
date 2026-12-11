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

import com.novacode.gmud.dto.request.RolePermissaoRequestDto;
import com.novacode.gmud.dto.response.RolePermissaoResponseDto;
import com.novacode.gmud.model.RolePermissao;

class RolePermissaoMapperTest {

    private final RolePermissaoMapper mapper = Mappers.getMapper(RolePermissaoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        RolePermissao target = new RolePermissao();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear RolePermissaoRequestDto completo e com campos nulos para RolePermissao")
    void deveMapearRequestParaModel() {
        // Arrange
        RolePermissaoRequestDto completo = populatedRecord(RolePermissaoRequestDto.class);
        RolePermissaoRequestDto nulo = nullRecord(RolePermissaoRequestDto.class);

        // Stub

        // Act
        RolePermissao modelCompleto = mapper.toModel(completo);
        RolePermissao modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear RolePermissao vazio e populado para RolePermissaoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        RolePermissao vazio = emptyModel(RolePermissao.class);
        RolePermissao populado = populatedModel(RolePermissao.class);

        // Stub

        // Act
        RolePermissaoResponseDto responseVazio = mapper.toResponse(vazio);
        RolePermissaoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar RolePermissao vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        RolePermissaoRequestDto completo = populatedRecord(RolePermissaoRequestDto.class);
        RolePermissaoRequestDto nulo = nullRecord(RolePermissaoRequestDto.class);
        RolePermissao targetVazio = emptyModel(RolePermissao.class);
        RolePermissao targetPopulado = populatedModel(RolePermissao.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}