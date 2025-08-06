package com.banking.user.mapper;

import com.banking.user.dto.UserRegistrationDto;
import com.banking.user.dto.UserResponseDto;
import com.banking.user.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-06T12:14:18+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.42.50.v20250628-1110, environment: Java 21.0.7 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public User toEntity(UserRegistrationDto dto) {
        if ( dto == null ) {
            return null;
        }

        User user = new User();

        user.setEmail( dto.getEmail() );
        user.setFirstName( dto.getFirstName() );
        user.setLastName( dto.getLastName() );
        user.setPhoneNumber( dto.getPhoneNumber() );
        user.setUsername( dto.getUsername() );

        user.setRole( dto.getRole() != null ? dto.getRole() : com.banking.user.entity.User.UserRole.CUSTOMER );

        return user;
    }

    @Override
    public UserResponseDto toResponseDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponseDto userResponseDto = new UserResponseDto();

        userResponseDto.setCreatedAt( user.getCreatedAt() );
        userResponseDto.setEmail( user.getEmail() );
        userResponseDto.setFirstName( user.getFirstName() );
        userResponseDto.setId( user.getId() );
        userResponseDto.setLastName( user.getLastName() );
        userResponseDto.setPhoneNumber( user.getPhoneNumber() );
        userResponseDto.setRole( user.getRole() );
        userResponseDto.setStatus( user.getStatus() );
        userResponseDto.setUpdatedAt( user.getUpdatedAt() );
        userResponseDto.setUsername( user.getUsername() );

        return userResponseDto;
    }
}
