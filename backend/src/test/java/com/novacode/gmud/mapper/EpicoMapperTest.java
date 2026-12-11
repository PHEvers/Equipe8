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

import com.novacode.gmud.dto.request.EpicoRequestDto;
import com.novacode.gmud.dto.response.EpicoResponseDto;
import com.novacode.gmud.model.Epico;

class EpicoMapperTest {

    private final EpicoMapper mapper = Mappers.getMapper(EpicoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Epico target = new Epico();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear EpicoRequestDto completo e com campos nulos para Epico")
    void deveMapearRequestParaModel() {
        // Arrange
        EpicoRequestDto completo = populatedRecord(EpicoRequestDto.class);
        EpicoRequestDto nulo = nullRecord(EpicoRequestDto.class);

        // Stub

        // Act
        Epico modelCompleto = mapper.toModel(completo);
        Epico modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Epico vazio e populado para EpicoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Epico vazio = emptyModel(Epico.class);
        Epico populado = populatedModel(Epico.class);

        // Stub

        // Act
        EpicoResponseDto responseVazio = mapper.toResponse(vazio);
        EpicoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Epico vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        EpicoRequestDto completo = populatedRecord(EpicoRequestDto.class);
        EpicoRequestDto nulo = nullRecord(EpicoRequestDto.class);
        Epico targetVazio = emptyModel(Epico.class);
        Epico targetPopulado = populatedModel(Epico.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}