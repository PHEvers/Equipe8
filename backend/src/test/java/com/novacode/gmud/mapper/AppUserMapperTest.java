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

import com.novacode.gmud.dto.request.AppUserRequestDto;
import com.novacode.gmud.dto.response.AppUserResponseDto;
import com.novacode.gmud.model.AppUser;

class AppUserMapperTest {

    private final AppUserMapper mapper = Mappers.getMapper(AppUserMapper.class);

    @Test
    @DisplayName("Deve tratar entradas nulas em toModel, toResponse e updateModel")
    void deveTratarEntradasNulas() {
        // Arrange
        AppUser target = new AppUser();

        // Stub

        // Act & Assert
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toResponse(null)).isNull();
        assertThatCode(() -> mapper.updateModel(null, target)).doesNotThrowAnyException();
        invokeProtectedNullGuards(mapper);
    }

    @Test
    @DisplayName("Deve mapear AppUserRequestDto completo e com campos nulos para AppUser")
    void deveMapearRequestParaModel() {
        // Arrange
        AppUserRequestDto completo = populatedRecord(AppUserRequestDto.class);
        AppUserRequestDto nulo = nullRecord(AppUserRequestDto.class);

        // Stub

        // Act
        AppUser modelCompleto = mapper.toModel(completo);
        AppUser modelNulo = mapper.toModel(nulo);

        // Assert
        assertThat(modelCompleto).isNotNull();
        assertModelMatchesRequest(completo, modelCompleto);
        assertThat(modelNulo).isNotNull();
    }

    @Test
    @DisplayName("Deve mapear AppUser vazio e populado para AppUserResponseDto")
    void deveMapearModelParaResponse() {
        // Arrange
        AppUser vazio = emptyModel(AppUser.class);
        AppUser populado = populatedModel(AppUser.class);

        // Stub

        // Act
        AppUserResponseDto responseVazio = mapper.toResponse(vazio);
        AppUserResponseDto responsePopulado = mapper.toResponse(populado);

        // Assert
        assertThat(responseVazio).isNotNull();
        assertResponseMatchesModel(vazio, responseVazio);
        assertThat(responsePopulado).isNotNull();
        assertResponseMatchesModel(populado, responsePopulado);
    }

    @Test
    @DisplayName("Deve atualizar AppUser vazio e populado via updateModel")
    void deveAtualizarModelViaUpdateModel() {
        // Arrange
        AppUserRequestDto completo = populatedRecord(AppUserRequestDto.class);
        AppUserRequestDto nulo = nullRecord(AppUserRequestDto.class);
        AppUser targetVazio = emptyModel(AppUser.class);
        AppUser targetPopulado = populatedModel(AppUser.class);

        // Stub

        // Act
        mapper.updateModel(completo, targetVazio);
        mapper.updateModel(nulo, targetPopulado);

        // Assert
        assertModelMatchesRequest(completo, targetVazio);
        assertThat(targetPopulado).isNotNull();
    }
}