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

import com.novacode.gmud.dto.request.SincronizacaoRequestDto;
import com.novacode.gmud.dto.response.SincronizacaoResponseDto;
import com.novacode.gmud.model.Sincronizacao;

class SincronizacaoMapperTest {

    private final SincronizacaoMapper mapper = Mappers.getMapper(SincronizacaoMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Sincronizacao target = new Sincronizacao();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear SincronizacaoRequestDto completo e com campos nulos para Sincronizacao")
    void deveMapearRequestParaModel() {
        // Arrange
        SincronizacaoRequestDto completo = populatedRecord(SincronizacaoRequestDto.class);
        SincronizacaoRequestDto nulo = nullRecord(SincronizacaoRequestDto.class);

        // Stub

        // Act
        Sincronizacao modelCompleto = mapper.toModel(completo);
        Sincronizacao modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Sincronizacao vazio e populado para SincronizacaoResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Sincronizacao vazio = emptyModel(Sincronizacao.class);
        Sincronizacao populado = populatedModel(Sincronizacao.class);

        // Stub

        // Act
        SincronizacaoResponseDto responseVazio = mapper.toResponse(vazio);
        SincronizacaoResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Sincronizacao vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        SincronizacaoRequestDto completo = populatedRecord(SincronizacaoRequestDto.class);
        SincronizacaoRequestDto nulo = nullRecord(SincronizacaoRequestDto.class);
        Sincronizacao targetVazio = emptyModel(Sincronizacao.class);
        Sincronizacao targetPopulado = populatedModel(Sincronizacao.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}