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

import com.novacode.gmud.dto.request.TimerSessaoRequestDto;
import com.novacode.gmud.dto.response.TimerSessaoResponseDto;
import com.novacode.gmud.model.TimerSessao;

class TimerSessaoMapperTest {

    private final TimerSessaoMapper mapper = Mappers.getMapper(TimerSessaoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        TimerSessao target = new TimerSessao();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear TimerSessaoRequestDto completo e com campos nulos para TimerSessao")
    void deveMapearRequestParaModel() {
        // Arrange
        TimerSessaoRequestDto completo = populatedRecord(TimerSessaoRequestDto.class);
        TimerSessaoRequestDto nulo = nullRecord(TimerSessaoRequestDto.class);

        // Stub

        // Act
        TimerSessao modelCompleto = mapper.toModel(completo);
        TimerSessao modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear TimerSessao vazio e populado para TimerSessaoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        TimerSessao vazio = emptyModel(TimerSessao.class);
        TimerSessao populado = populatedModel(TimerSessao.class);

        // Stub

        // Act
        TimerSessaoResponseDto responseVazio = mapper.toResponse(vazio);
        TimerSessaoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar TimerSessao vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        TimerSessaoRequestDto completo = populatedRecord(TimerSessaoRequestDto.class);
        TimerSessaoRequestDto nulo = nullRecord(TimerSessaoRequestDto.class);
        TimerSessao targetVazio = emptyModel(TimerSessao.class);
        TimerSessao targetPopulado = populatedModel(TimerSessao.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}