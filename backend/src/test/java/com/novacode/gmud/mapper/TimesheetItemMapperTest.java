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

import com.novacode.gmud.dto.request.TimesheetItemRequestDto;
import com.novacode.gmud.dto.response.TimesheetItemResponseDto;
import com.novacode.gmud.model.TimesheetItem;

class TimesheetItemMapperTest {

    private final TimesheetItemMapper mapper = Mappers.getMapper(TimesheetItemMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        TimesheetItem target = new TimesheetItem();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear TimesheetItemRequestDto completo e com campos nulos para TimesheetItem")
    void deveMapearRequestParaModel() {
        // Arrange
        TimesheetItemRequestDto completo = populatedRecord(TimesheetItemRequestDto.class);
        TimesheetItemRequestDto nulo = nullRecord(TimesheetItemRequestDto.class);

        // Stub

        // Act
        TimesheetItem modelCompleto = mapper.toModel(completo);
        TimesheetItem modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear TimesheetItem vazio e populado para TimesheetItemResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        TimesheetItem vazio = emptyModel(TimesheetItem.class);
        TimesheetItem populado = populatedModel(TimesheetItem.class);

        // Stub

        // Act
        TimesheetItemResponseDto responseVazio = mapper.toResponse(vazio);
        TimesheetItemResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar TimesheetItem vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        TimesheetItemRequestDto completo = populatedRecord(TimesheetItemRequestDto.class);
        TimesheetItemRequestDto nulo = nullRecord(TimesheetItemRequestDto.class);
        TimesheetItem targetVazio = emptyModel(TimesheetItem.class);
        TimesheetItem targetPopulado = populatedModel(TimesheetItem.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}