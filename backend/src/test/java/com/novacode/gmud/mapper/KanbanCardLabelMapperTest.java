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

import com.novacode.gmud.dto.request.KanbanCardLabelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelResponseDto;
import com.novacode.gmud.model.KanbanCardLabel;

class KanbanCardLabelMapperTest {

    private final KanbanCardLabelMapper mapper = Mappers.getMapper(KanbanCardLabelMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        KanbanCardLabel target = new KanbanCardLabel();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear KanbanCardLabelRequestDto completo e com campos nulos para KanbanCardLabel")
    void deveMapearRequestParaModel() {
        // Arrange
        KanbanCardLabelRequestDto completo = populatedRecord(KanbanCardLabelRequestDto.class);
        KanbanCardLabelRequestDto nulo = nullRecord(KanbanCardLabelRequestDto.class);

        // Stub

        // Act
        KanbanCardLabel modelCompleto = mapper.toModel(completo);
        KanbanCardLabel modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear KanbanCardLabel vazio e populado para KanbanCardLabelResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        KanbanCardLabel vazio = emptyModel(KanbanCardLabel.class);
        KanbanCardLabel populado = populatedModel(KanbanCardLabel.class);

        // Stub

        // Act
        KanbanCardLabelResponseDto responseVazio = mapper.toResponse(vazio);
        KanbanCardLabelResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar KanbanCardLabel vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        KanbanCardLabelRequestDto completo = populatedRecord(KanbanCardLabelRequestDto.class);
        KanbanCardLabelRequestDto nulo = nullRecord(KanbanCardLabelRequestDto.class);
        KanbanCardLabel targetVazio = emptyModel(KanbanCardLabel.class);
        KanbanCardLabel targetPopulado = populatedModel(KanbanCardLabel.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}