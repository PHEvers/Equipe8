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

import com.novacode.gmud.dto.request.SprintRequestDto;
import com.novacode.gmud.dto.response.SprintResponseDto;
import com.novacode.gmud.model.Sprint;

class SprintMapperTest {

    private final SprintMapper mapper = Mappers.getMapper(SprintMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Sprint target = new Sprint();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear SprintRequestDto completo e com campos nulos para Sprint")
    void deveMapearRequestParaModel() {
        // Arrange
        SprintRequestDto completo = populatedRecord(SprintRequestDto.class);
        SprintRequestDto nulo = nullRecord(SprintRequestDto.class);

        // Stub

        // Act
        Sprint modelCompleto = mapper.toModel(completo);
        Sprint modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Sprint vazio e populado para SprintResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Sprint vazio = emptyModel(Sprint.class);
        Sprint populado = populatedModel(Sprint.class);

        // Stub

        // Act
        SprintResponseDto responseVazio = mapper.toResponse(vazio);
        SprintResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Sprint vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        SprintRequestDto completo = populatedRecord(SprintRequestDto.class);
        SprintRequestDto nulo = nullRecord(SprintRequestDto.class);
        Sprint targetVazio = emptyModel(Sprint.class);
        Sprint targetPopulado = populatedModel(Sprint.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}