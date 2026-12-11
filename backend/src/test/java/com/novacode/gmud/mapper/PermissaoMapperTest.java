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

import com.novacode.gmud.dto.request.PermissaoRequestDto;
import com.novacode.gmud.dto.response.PermissaoResponseDto;
import com.novacode.gmud.model.Permissao;

class PermissaoMapperTest {

    private final PermissaoMapper mapper = Mappers.getMapper(PermissaoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Permissao target = new Permissao();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear PermissaoRequestDto completo e com campos nulos para Permissao")
    void deveMapearRequestParaModel() {
        // Arrange
        PermissaoRequestDto completo = populatedRecord(PermissaoRequestDto.class);
        PermissaoRequestDto nulo = nullRecord(PermissaoRequestDto.class);

        // Stub

        // Act
        Permissao modelCompleto = mapper.toModel(completo);
        Permissao modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Permissao vazio e populado para PermissaoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Permissao vazio = emptyModel(Permissao.class);
        Permissao populado = populatedModel(Permissao.class);

        // Stub

        // Act
        PermissaoResponseDto responseVazio = mapper.toResponse(vazio);
        PermissaoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Permissao vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        PermissaoRequestDto completo = populatedRecord(PermissaoRequestDto.class);
        PermissaoRequestDto nulo = nullRecord(PermissaoRequestDto.class);
        Permissao targetVazio = emptyModel(Permissao.class);
        Permissao targetPopulado = populatedModel(Permissao.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}