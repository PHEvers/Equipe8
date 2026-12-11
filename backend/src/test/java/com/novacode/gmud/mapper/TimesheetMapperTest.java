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

import com.novacode.gmud.dto.request.TimesheetRequestDto;
import com.novacode.gmud.dto.response.TimesheetResponseDto;
import com.novacode.gmud.model.Timesheet;

class TimesheetMapperTest {

    private final TimesheetMapper mapper = Mappers.getMapper(TimesheetMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Timesheet target = new Timesheet();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear TimesheetRequestDto completo e com campos nulos para Timesheet")
    void deveMapearRequestParaModel() {
        // Arrange
        TimesheetRequestDto completo = populatedRecord(TimesheetRequestDto.class);
        TimesheetRequestDto nulo = nullRecord(TimesheetRequestDto.class);

        // Stub

        // Act
        Timesheet modelCompleto = mapper.toModel(completo);
        Timesheet modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Timesheet vazio e populado para TimesheetResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Timesheet vazio = emptyModel(Timesheet.class);
        Timesheet populado = populatedModel(Timesheet.class);

        // Stub

        // Act
        TimesheetResponseDto responseVazio = mapper.toResponse(vazio);
        TimesheetResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Timesheet vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        TimesheetRequestDto completo = populatedRecord(TimesheetRequestDto.class);
        TimesheetRequestDto nulo = nullRecord(TimesheetRequestDto.class);
        Timesheet targetVazio = emptyModel(Timesheet.class);
        Timesheet targetPopulado = populatedModel(Timesheet.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}