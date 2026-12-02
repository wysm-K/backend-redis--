package com.eurasia.pro_skill.converter;

import com.eurasia.pro_skill.domain.User;
import com.eurasia.pro_skill.entity.UserEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-25T09:15:58+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 23.0.2 (Oracle Corporation)"
)
@Component
public class UserConverterImpl implements UserConverter {

    @Override
    public User toDomain(UserEntity entity) {
        if ( entity == null ) {
            return null;
        }

        User user = new User();

        user.setId( entity.getId() );
        user.setUsername( entity.getUsername() );
        user.setDisplayName( entity.getDisplayName() );
        user.setRole( entity.getRole() );
        user.setEmail( entity.getEmail() );
        user.setPhone( entity.getPhone() );
        user.setStatus( entity.getStatus() );
        user.setCreatedAt( entity.getCreatedAt() );
        user.setUpdatedAt( entity.getUpdatedAt() );

        return user;
    }

    @Override
    public UserEntity toEntity(User domain) {
        if ( domain == null ) {
            return null;
        }

        UserEntity userEntity = new UserEntity();

        userEntity.setId( domain.getId() );
        userEntity.setUsername( domain.getUsername() );
        userEntity.setDisplayName( domain.getDisplayName() );
        userEntity.setRole( domain.getRole() );
        userEntity.setEmail( domain.getEmail() );
        userEntity.setPhone( domain.getPhone() );
        userEntity.setStatus( domain.getStatus() );
        userEntity.setCreatedAt( domain.getCreatedAt() );
        userEntity.setUpdatedAt( domain.getUpdatedAt() );

        return userEntity;
    }
}
