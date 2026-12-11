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

import com.novacode.gmud.dto.request.KanbanCardLabelRelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelRelResponseDto;
import com.novacode.gmud.model.KanbanCardLabelRel;

class KanbanCardLabelRelMapperTest {

    private final KanbanCardLabelRelMapper mapper = Mappers.getMapper(KanbanCardLabelRelMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        KanbanCardLabelRel target = new KanbanCardLabelRel();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear KanbanCardLabelRelRequestDto completo e com campos nulos para KanbanCardLabelRel")
    void deveMapearRequestParaModel() {
        // Arrange
        KanbanCardLabelRelRequestDto completo = populatedRecord(KanbanCardLabelRelRequestDto.class);
        KanbanCardLabelRelRequestDto nulo = nullRecord(KanbanCardLabelRelRequestDto.class);

        // Stub

        // Act
        KanbanCardLabelRel modelCompleto = mapper.toModel(completo);
        KanbanCardLabelRel modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear KanbanCardLabelRel vazio e populado para KanbanCardLabelRelResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        KanbanCardLabelRel vazio = emptyModel(KanbanCardLabelRel.class);
        KanbanCardLabelRel populado = populatedModel(KanbanCardLabelRel.class);

        // Stub

        // Act
        KanbanCardLabelRelResponseDto responseVazio = mapper.toResponse(vazio);
        KanbanCardLabelRelResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar KanbanCardLabelRel vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        KanbanCardLabelRelRequestDto completo = populatedRecord(KanbanCardLabelRelRequestDto.class);
        KanbanCardLabelRelRequestDto nulo = nullRecord(KanbanCardLabelRelRequestDto.class);
        KanbanCardLabelRel targetVazio = emptyModel(KanbanCardLabelRel.class);
        KanbanCardLabelRel targetPopulado = populatedModel(KanbanCardLabelRel.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}