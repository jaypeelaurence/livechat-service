package com.liveChat.livechatservice.dto.page;

import lombok.Data;

import java.util.List;

@Data
public class PagedResponseDTO<T> {

    private List<T> content;

    private PageableDTO pageable;
    private boolean last;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private int size;
    private int number;
    private SortDTO sort;
    private int numberOfElements;
    private boolean empty;

    // Constructors, Getters, and Setters...
}

