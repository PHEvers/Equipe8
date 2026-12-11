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

import com.novacode.gmud.dto.request.TimerPausaRequestDto;
import com.novacode.gmud.dto.response.TimerPausaResponseDto;
import com.novacode.gmud.model.TimerPausa;

class TimerPausaMapperTest {

    private final TimerPausaMapper mapper = Mappers.getMapper(TimerPausaMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        TimerPausa target = new TimerPausa();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear TimerPausaRequestDto completo e com campos nulos para TimerPausa")
    void deveMapearRequestParaModel() {
        // Arrange
        TimerPausaRequestDto completo = populatedRecord(TimerPausaRequestDto.class);
        TimerPausaRequestDto nulo = nullRecord(TimerPausaRequestDto.class);

        // Stub

        // Act
        TimerPausa modelCompleto = mapper.toModel(completo);
        TimerPausa modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear TimerPausa vazio e populado para TimerPausaResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        TimerPausa vazio = emptyModel(TimerPausa.class);
        TimerPausa populado = populatedModel(TimerPausa.class);

        // Stub

        // Act
        TimerPausaResponseDto responseVazio = mapper.toResponse(vazio);
        TimerPausaResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar TimerPausa vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        TimerPausaRequestDto completo = populatedRecord(TimerPausaRequestDto.class);
        TimerPausaRequestDto nulo = nullRecord(TimerPausaRequestDto.class);
        TimerPausa targetVazio = emptyModel(TimerPausa.class);
        TimerPausa targetPopulado = populatedModel(TimerPausa.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}