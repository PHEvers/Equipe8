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

import com.novacode.gmud.dto.request.KanbanCardHistoricoRequestDto;
import com.novacode.gmud.dto.response.KanbanCardHistoricoResponseDto;
import com.novacode.gmud.model.KanbanCardHistorico;

class KanbanCardHistoricoMapperTest {

    private final KanbanCardHistoricoMapper mapper = Mappers.getMapper(KanbanCardHistoricoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        KanbanCardHistorico target = new KanbanCardHistorico();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear KanbanCardHistoricoRequestDto completo e com campos nulos para KanbanCardHistorico")
    void deveMapearRequestParaModel() {
        // Arrange
        KanbanCardHistoricoRequestDto completo = populatedRecord(KanbanCardHistoricoRequestDto.class);
        KanbanCardHistoricoRequestDto nulo = nullRecord(KanbanCardHistoricoRequestDto.class);

        // Stub

        // Act
        KanbanCardHistorico modelCompleto = mapper.toModel(completo);
        KanbanCardHistorico modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear KanbanCardHistorico vazio e populado para KanbanCardHistoricoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        KanbanCardHistorico vazio = emptyModel(KanbanCardHistorico.class);
        KanbanCardHistorico populado = populatedModel(KanbanCardHistorico.class);

        // Stub

        // Act
        KanbanCardHistoricoResponseDto responseVazio = mapper.toResponse(vazio);
        KanbanCardHistoricoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar KanbanCardHistorico vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        KanbanCardHistoricoRequestDto completo = populatedRecord(KanbanCardHistoricoRequestDto.class);
        KanbanCardHistoricoRequestDto nulo = nullRecord(KanbanCardHistoricoRequestDto.class);
        KanbanCardHistorico targetVazio = emptyModel(KanbanCardHistorico.class);
        KanbanCardHistorico targetPopulado = populatedModel(KanbanCardHistorico.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}