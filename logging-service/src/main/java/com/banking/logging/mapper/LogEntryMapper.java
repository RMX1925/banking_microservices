package com.banking.logging.mapper;

import com.banking.logging.dto.LogEntryRequestDto;
import com.banking.logging.dto.LogEntryResponseDto;
import com.banking.logging.entity.LogEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LogEntryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    LogEntry toEntity(LogEntryRequestDto dto);

    LogEntryResponseDto toResponseDto(LogEntry entity);
}
