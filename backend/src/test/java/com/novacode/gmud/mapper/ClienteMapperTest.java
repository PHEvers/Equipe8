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

import com.novacode.gmud.dto.request.ClienteRequestDto;
import com.novacode.gmud.dto.response.ClienteResponseDto;
import com.novacode.gmud.model.Cliente;

class ClienteMapperTest {

    private final ClienteMapper mapper = Mappers.getMapper(ClienteMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        Cliente target = new Cliente();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear ClienteRequestDto completo e com campos nulos para Cliente")
    void deveMapearRequestParaModel() {
        // Arrange
        ClienteRequestDto completo = populatedRecord(ClienteRequestDto.class);
        ClienteRequestDto nulo = nullRecord(ClienteRequestDto.class);

        // Stub

        // Act
        Cliente modelCompleto = mapper.toModel(completo);
        Cliente modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear Cliente vazio e populado para ClienteResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        Cliente vazio = emptyModel(Cliente.class);
        Cliente populado = populatedModel(Cliente.class);

        // Stub

        // Act
        ClienteResponseDto responseVazio = mapper.toResponse(vazio);
        ClienteResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar Cliente vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        ClienteRequestDto completo = populatedRecord(ClienteRequestDto.class);
        ClienteRequestDto nulo = nullRecord(ClienteRequestDto.class);
        Cliente targetVazio = emptyModel(Cliente.class);
        Cliente targetPopulado = populatedModel(Cliente.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}