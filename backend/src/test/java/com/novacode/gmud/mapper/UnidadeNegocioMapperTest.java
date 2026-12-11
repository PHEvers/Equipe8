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

import com.novacode.gmud.dto.request.UnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UnidadeNegocioResponseDto;
import com.novacode.gmud.model.UnidadeNegocio;

class UnidadeNegocioMapperTest {

    private final UnidadeNegocioMapper mapper = Mappers.getMapper(UnidadeNegocioMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        UnidadeNegocio target = new UnidadeNegocio();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear UnidadeNegocioRequestDto completo e com campos nulos para UnidadeNegocio")
    void deveMapearRequestParaModel() {
        // Arrange
        UnidadeNegocioRequestDto completo = populatedRecord(UnidadeNegocioRequestDto.class);
        UnidadeNegocioRequestDto nulo = nullRecord(UnidadeNegocioRequestDto.class);

        // Stub

        // Act
        UnidadeNegocio modelCompleto = mapper.toModel(completo);
        UnidadeNegocio modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear UnidadeNegocio vazio e populado para UnidadeNegocioResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        UnidadeNegocio vazio = emptyModel(UnidadeNegocio.class);
        UnidadeNegocio populado = populatedModel(UnidadeNegocio.class);

        // Stub

        // Act
        UnidadeNegocioResponseDto responseVazio = mapper.toResponse(vazio);
        UnidadeNegocioResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar UnidadeNegocio vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        UnidadeNegocioRequestDto completo = populatedRecord(UnidadeNegocioRequestDto.class);
        UnidadeNegocioRequestDto nulo = nullRecord(UnidadeNegocioRequestDto.class);
        UnidadeNegocio targetVazio = emptyModel(UnidadeNegocio.class);
        UnidadeNegocio targetPopulado = populatedModel(UnidadeNegocio.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}