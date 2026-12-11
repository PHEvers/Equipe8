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

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import com.novacode.gmud.dto.response.DecisaoExecutivaResponseDto;
import com.novacode.gmud.model.DecisaoExecutiva;

class DecisaoExecutivaMapperTest {

    private final DecisaoExecutivaMapper mapper = Mappers.getMapper(DecisaoExecutivaMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        DecisaoExecutiva target = new DecisaoExecutiva();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear DecisaoExecutivaRequestDto completo e com campos nulos para DecisaoExecutiva")
    void deveMapearRequestParaModel() {
        // Arrange
        DecisaoExecutivaRequestDto completo = populatedRecord(DecisaoExecutivaRequestDto.class);
        DecisaoExecutivaRequestDto nulo = nullRecord(DecisaoExecutivaRequestDto.class);

        // Stub

        // Act
        DecisaoExecutiva modelCompleto = mapper.toModel(completo);
        DecisaoExecutiva modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear DecisaoExecutiva vazio e populado para DecisaoExecutivaResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        DecisaoExecutiva vazio = emptyModel(DecisaoExecutiva.class);
        DecisaoExecutiva populado = populatedModel(DecisaoExecutiva.class);

        // Stub

        // Act
        DecisaoExecutivaResponseDto responseVazio = mapper.toResponse(vazio);
        DecisaoExecutivaResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar DecisaoExecutiva vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        DecisaoExecutivaRequestDto completo = populatedRecord(DecisaoExecutivaRequestDto.class);
        DecisaoExecutivaRequestDto nulo = nullRecord(DecisaoExecutivaRequestDto.class);
        DecisaoExecutiva targetVazio = emptyModel(DecisaoExecutiva.class);
        DecisaoExecutiva targetPopulado = populatedModel(DecisaoExecutiva.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}