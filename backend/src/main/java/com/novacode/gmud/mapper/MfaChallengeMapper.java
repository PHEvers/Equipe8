package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.MfaChallengeRequestDto;
import com.novacode.gmud.dto.response.MfaChallengeResponseDto;
import com.novacode.gmud.model.MfaChallenge;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MfaChallengeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "failedAttempts", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    MfaChallenge toModel(MfaChallengeRequestDto dto);

    @Mapping(target = "userId", source = "user.id")
    MfaChallengeResponseDto toResponse(MfaChallenge model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "failedAttempts", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateModel(MfaChallengeRequestDto dto, @MappingTarget MfaChallenge model);
}