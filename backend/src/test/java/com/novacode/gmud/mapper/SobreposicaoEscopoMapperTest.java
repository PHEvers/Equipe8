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

import com.novacode.gmud.dto.request.SobreposicaoEscopoRequestDto;
import com.novacode.gmud.dto.response.SobreposicaoEscopoResponseDto;
import com.novacode.gmud.model.SobreposicaoEscopo;

class SobreposicaoEscopoMapperTest {

    private final SobreposicaoEscopoMapper mapper = Mappers.getMapper(SobreposicaoEscopoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        SobreposicaoEscopo target = new SobreposicaoEscopo();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear SobreposicaoEscopoRequestDto completo e com campos nulos para SobreposicaoEscopo")
    void deveMapearRequestParaModel() {
        // Arrange
        SobreposicaoEscopoRequestDto completo = populatedRecord(SobreposicaoEscopoRequestDto.class);
        SobreposicaoEscopoRequestDto nulo = nullRecord(SobreposicaoEscopoRequestDto.class);

        // Stub

        // Act
        SobreposicaoEscopo modelCompleto = mapper.toModel(completo);
        SobreposicaoEscopo modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear SobreposicaoEscopo vazio e populado para SobreposicaoEscopoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        SobreposicaoEscopo vazio = emptyModel(SobreposicaoEscopo.class);
        SobreposicaoEscopo populado = populatedModel(SobreposicaoEscopo.class);

        // Stub

        // Act
        SobreposicaoEscopoResponseDto responseVazio = mapper.toResponse(vazio);
        SobreposicaoEscopoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar SobreposicaoEscopo vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        SobreposicaoEscopoRequestDto completo = populatedRecord(SobreposicaoEscopoRequestDto.class);
        SobreposicaoEscopoRequestDto nulo = nullRecord(SobreposicaoEscopoRequestDto.class);
        SobreposicaoEscopo targetVazio = emptyModel(SobreposicaoEscopo.class);
        SobreposicaoEscopo targetPopulado = populatedModel(SobreposicaoEscopo.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}