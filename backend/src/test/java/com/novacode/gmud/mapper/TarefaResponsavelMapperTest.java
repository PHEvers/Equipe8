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

import com.novacode.gmud.dto.request.TarefaResponsavelRequestDto;
import com.novacode.gmud.dto.response.TarefaResponsavelResponseDto;
import com.novacode.gmud.model.TarefaResponsavel;

class TarefaResponsavelMapperTest {

    private final TarefaResponsavelMapper mapper = Mappers.getMapper(TarefaResponsavelMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        TarefaResponsavel target = new TarefaResponsavel();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear TarefaResponsavelRequestDto completo e com campos nulos para TarefaResponsavel")
    void deveMapearRequestParaModel() {
        // Arrange
        TarefaResponsavelRequestDto completo = populatedRecord(TarefaResponsavelRequestDto.class);
        TarefaResponsavelRequestDto nulo = nullRecord(TarefaResponsavelRequestDto.class);

        // Stub

        // Act
        TarefaResponsavel modelCompleto = mapper.toModel(completo);
        TarefaResponsavel modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear TarefaResponsavel vazio e populado para TarefaResponsavelResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        TarefaResponsavel vazio = emptyModel(TarefaResponsavel.class);
        TarefaResponsavel populado = populatedModel(TarefaResponsavel.class);

        // Stub

        // Act
        TarefaResponsavelResponseDto responseVazio = mapper.toResponse(vazio);
        TarefaResponsavelResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar TarefaResponsavel vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        TarefaResponsavelRequestDto completo = populatedRecord(TarefaResponsavelRequestDto.class);
        TarefaResponsavelRequestDto nulo = nullRecord(TarefaResponsavelRequestDto.class);
        TarefaResponsavel targetVazio = emptyModel(TarefaResponsavel.class);
        TarefaResponsavel targetPopulado = populatedModel(TarefaResponsavel.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}