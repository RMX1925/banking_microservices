package com.banking.logging.mapper;

import com.banking.logging.dto.LogEntryRequestDto;
import com.banking.logging.dto.LogEntryResponseDto;
import com.banking.logging.entity.LogEntry;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-06T12:14:17+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.42.50.v20250628-1110, environment: Java 21.0.7 (Eclipse Adoptium)"
)
@Component
public class LogEntryMapperImpl implements LogEntryMapper {

    @Override
    public LogEntry toEntity(LogEntryRequestDto dto) {
        if ( dto == null ) {
            return null;
        }

        LogEntry.LogEntryBuilder logEntry = LogEntry.builder();

        logEntry.correlationId( dto.getCorrelationId() );
        logEntry.exceptionTrace( dto.getExceptionTrace() );
        logEntry.ipAddress( dto.getIpAddress() );
        logEntry.logLevel( dto.getLogLevel() );
        logEntry.loggerName( dto.getLoggerName() );
        logEntry.message( dto.getMessage() );
        logEntry.requestUri( dto.getRequestUri() );
        logEntry.serviceName( dto.getServiceName() );
        logEntry.sessionId( dto.getSessionId() );
        logEntry.timestamp( dto.getTimestamp() );
        logEntry.userId( dto.getUserId() );

        return logEntry.build();
    }

    @Override
    public LogEntryResponseDto toResponseDto(LogEntry entity) {
        if ( entity == null ) {
            return null;
        }

        LogEntryResponseDto.LogEntryResponseDtoBuilder logEntryResponseDto = LogEntryResponseDto.builder();

        logEntryResponseDto.correlationId( entity.getCorrelationId() );
        logEntryResponseDto.createdAt( entity.getCreatedAt() );
        logEntryResponseDto.exceptionTrace( entity.getExceptionTrace() );
        logEntryResponseDto.id( entity.getId() );
        logEntryResponseDto.ipAddress( entity.getIpAddress() );
        logEntryResponseDto.logLevel( entity.getLogLevel() );
        logEntryResponseDto.loggerName( entity.getLoggerName() );
        logEntryResponseDto.message( entity.getMessage() );
        logEntryResponseDto.requestUri( entity.getRequestUri() );
        logEntryResponseDto.serviceName( entity.getServiceName() );
        logEntryResponseDto.sessionId( entity.getSessionId() );
        logEntryResponseDto.timestamp( entity.getTimestamp() );
        logEntryResponseDto.userId( entity.getUserId() );

        return logEntryResponseDto.build();
    }
}
