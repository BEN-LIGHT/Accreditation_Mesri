package univ.gov.campusfaso.dgri_accreditation.utils;

import org.modelmapper.ModelMapper;

import java.util.List;

public final class MapperUtil {

    private MapperUtil() {
    }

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
                .toList();
    }

    public static <D, E> List<E> mapDtoListToEntityList(List<D> dtos, Class<E> entityClass) {
        return dtos.stream()
                .map(dto -> mapDtoToEntity(dto, entityClass))
                .toList();
    }

}
