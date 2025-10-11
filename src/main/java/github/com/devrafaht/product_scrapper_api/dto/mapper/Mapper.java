package github.com.devrafaht.product_scrapper_api.dto.mapper;

import github.com.devrafaht.product_scrapper_api.dto.PageableDto;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class Mapper {

    private final ModelMapper mapper;

    public <S, D> D map(S source, Class<D> destinationClass) {
        return mapper.map(source, destinationClass);
    }

    public <S, D> List<D> map(List<S> source, Class<D> destinationClass) {
        return source.stream()
                .map(element -> map(element, destinationClass))
                .toList();
    }

    public PageableDto map(Page page) {
        return new ModelMapper().map(page, PageableDto.class);
    }

    public <S, T> PageableDto map(List<S> sourceList, Pageable pageable, Class<T> targetClass) {
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), sourceList.size());

        List<T> paginatedList = sourceList.subList(start, end).stream()
                .map(element -> mapper.map(element, targetClass))
                .collect(Collectors.toList());

        Page<T> page = new PageImpl<>(paginatedList, pageable, sourceList.size());

        return map(page);
    }

}
