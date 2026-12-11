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

import com.novacode.gmud.dto.request.AnexoRequestDto;
import com.novacode.gmud.dto.response.AnexoResponseDto;
import com.novacode.gmud.model.Anexo;

class AnexoMapperTest {

    private final AnexoMapper mapper = Mappers.getMapper(AnexoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Anexo target = new Anexo();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear AnexoRequestDto completo e com campos nulos para Anexo")
    void deveMapearRequestParaModel() {
        // Arrange
        AnexoRequestDto completo = populatedRecord(AnexoRequestDto.class);
        AnexoRequestDto nulo = nullRecord(AnexoRequestDto.class);

        // Stub

        // Act
        Anexo modelCompleto = mapper.toModel(completo);
        Anexo modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Anexo vazio e populado para AnexoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Anexo vazio = emptyModel(Anexo.class);
        Anexo populado = populatedModel(Anexo.class);

        // Stub

        // Act
        AnexoResponseDto responseVazio = mapper.toResponse(vazio);
        AnexoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Anexo vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        AnexoRequestDto completo = populatedRecord(AnexoRequestDto.class);
        AnexoRequestDto nulo = nullRecord(AnexoRequestDto.class);
        Anexo targetVazio = emptyModel(Anexo.class);
        Anexo targetPopulado = populatedModel(Anexo.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}