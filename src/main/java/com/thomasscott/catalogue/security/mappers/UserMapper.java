package com.thomasscott.catalogue.security.mappers;

import com.thomasscott.catalogue.security.dtos.UserDTO;
import com.thomasscott.catalogue.security.dtos.response.UserResponseDTO;
import com.thomasscott.catalogue.security.entities.Permission;
import com.thomasscott.catalogue.security.entities.Role;
import com.thomasscott.catalogue.security.entities.User;
import com.thomasscott.catalogue.security.enums.RoleEnum;

import java.util.stream.Stream;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Collections;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "tenantId", source = "tenant.tenantId")
    @Mapping(target = "tenantName", source = "tenant.name")
    @Mapping(target = "password", source = "passwordHash")
    @Mapping(target = "id", source = "userId")
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleAndPermissionNames")
    UserDTO toDto(User user);
    
    
    @Named("roleAndPermissionNames")
    default Set<String> roleAndPermissionNames(Set<Role> roles) {
        if (roles == null) {
            return Collections.emptySet();
        }
        return roles.stream()
            .<String>flatMap(role -> Stream
                    .concat(role.getPermissions().stream()
                            .map(Permission::getPermissionName),
                            Stream.of(role.getName().toString())))
            .collect(Collectors.toSet());
    }


    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "role", source = "roles", qualifiedByName = "roleName")
    UserResponseDTO toUserResponseDTO(User user);

    @Named("roleName")
    default RoleEnum roleName(Set<Role> roles) {

        return roles.stream()
            .map(Role::getName).findFirst().get();
    }
}   
