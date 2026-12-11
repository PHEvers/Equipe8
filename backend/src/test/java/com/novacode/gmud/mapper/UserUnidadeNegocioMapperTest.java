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

import com.novacode.gmud.dto.request.UserUnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UserUnidadeNegocioResponseDto;
import com.novacode.gmud.model.UserUnidadeNegocio;

class UserUnidadeNegocioMapperTest {

    private final UserUnidadeNegocioMapper mapper = Mappers.getMapper(UserUnidadeNegocioMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        UserUnidadeNegocio target = new UserUnidadeNegocio();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear UserUnidadeNegocioRequestDto completo e com campos nulos para UserUnidadeNegocio")
    void deveMapearRequestParaModel() {
        // Arrange
        UserUnidadeNegocioRequestDto completo = populatedRecord(UserUnidadeNegocioRequestDto.class);
        UserUnidadeNegocioRequestDto nulo = nullRecord(UserUnidadeNegocioRequestDto.class);

        // Stub

        // Act
        UserUnidadeNegocio modelCompleto = mapper.toModel(completo);
        UserUnidadeNegocio modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear UserUnidadeNegocio vazio e populado para UserUnidadeNegocioResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        UserUnidadeNegocio vazio = emptyModel(UserUnidadeNegocio.class);
        UserUnidadeNegocio populado = populatedModel(UserUnidadeNegocio.class);

        // Stub

        // Act
        UserUnidadeNegocioResponseDto responseVazio = mapper.toResponse(vazio);
        UserUnidadeNegocioResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar UserUnidadeNegocio vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        UserUnidadeNegocioRequestDto completo = populatedRecord(UserUnidadeNegocioRequestDto.class);
        UserUnidadeNegocioRequestDto nulo = nullRecord(UserUnidadeNegocioRequestDto.class);
        UserUnidadeNegocio targetVazio = emptyModel(UserUnidadeNegocio.class);
        UserUnidadeNegocio targetPopulado = populatedModel(UserUnidadeNegocio.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}