package univ.gov.campusfaso.accreditations_service.utils;

import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.stream.Collectors;

public class MapperUtil {
    private static final ModelMapper modelMapper = new ModelMapper();

    public static <D, E> E mapDtoToEntity(D dto, Class<E> entityClass) {
        return modelMapper.map(dto, entityClass);
    }

    public static <E, D> D mapEntityToDto(E entity, Class<D> dtoClass) {
        return modelMapper.map(entity, dtoClass);
    }

    public static <E, D> List<D> mapEntityListToDtoList(List<E> entities, Class<D> dtoClass) {
        return entities.stream()
                .map(entity -> mapEntityToDto(entity, dtoClass))
                .collect(Collectors.toList());
    }

    public static <D, E> List<E> mapDtoListToEntityList(List<D> dtos, Class<E> entityClass) {
        return dtos.stream()
                .map(dto -> mapDtoToEntity(dto, entityClass))
                .collect(Collectors.toList());
    }

}
