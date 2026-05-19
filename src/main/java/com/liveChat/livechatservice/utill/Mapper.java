package com.liveChat.livechatservice.utill;

import com.liveChat.livechatservice.dto.page.PageableDTO;
import com.liveChat.livechatservice.dto.page.PagedResponseDTO;
import com.liveChat.livechatservice.dto.page.SortDTO;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Mapper {

    public <T> PagedResponseDTO<T> toPagedResponseDTO(Page<T> page) {

        List<T> content = page.getContent();

        SortDTO sortDTO = new SortDTO();
        sortDTO.setEmpty(page.getSort().isEmpty());
        sortDTO.setSorted(page.getSort().isSorted());
        sortDTO.setUnsorted(!page.getSort().isSorted());

        PageableDTO pageableDTO = new PageableDTO();
        pageableDTO.setSort(sortDTO);
        pageableDTO.setOffset(page.getPageable().getPageNumber() * page.getPageable().getPageSize());
        pageableDTO.setPageNumber(page.getNumber() + 1);  // starting from 1
        pageableDTO.setPageSize(page.getSize());
        pageableDTO.setPaged(true); // This is always true for pageable results
        pageableDTO.setUnpaged(false); // This is always false for pageable results

        PagedResponseDTO<T> responseDTO = new PagedResponseDTO<>();
        responseDTO.setContent(content);
        responseDTO.setPageable(pageableDTO);
        responseDTO.setLast(page.isLast());
        responseDTO.setTotalElements(page.getTotalElements());
        responseDTO.setTotalPages(page.getTotalPages());
        responseDTO.setFirst(page.isFirst());
        responseDTO.setSize(page.getSize());
        responseDTO.setNumber(page.getNumber() + 1);  // starting from 1
        responseDTO.setSort(sortDTO);
        responseDTO.setNumberOfElements(page.getNumberOfElements());
        responseDTO.setEmpty(page.isEmpty());

        return responseDTO;
    }
}
