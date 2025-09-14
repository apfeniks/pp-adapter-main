package com.example.pp.mapper;

import com.example.pp.dto.ClientDto;
import com.example.pp.dto.ClientResponseDto;
import com.example.pp.entity.ClientEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    @Mapping(source = "fullname", target = "fullName")
    ClientResponseDto toResponseDto (ClientEntity e);

    @Mapping(source = "fullname", target = "fullName")
    List<ClientResponseDto>toResponseDto(List<ClientEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fullname", expression = "java(dto.getName() + \" \" + dto.getMiddleName())")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "birthday", source = "birthday")
    @Mapping(target = "messageSend", constant = "false")
    ClientEntity toNewEntity(ClientDto dto);
}
