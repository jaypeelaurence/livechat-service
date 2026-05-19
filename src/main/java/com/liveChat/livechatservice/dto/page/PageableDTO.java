package com.liveChat.livechatservice.dto.page;

import lombok.Data;

@Data

public class PageableDTO {
    private SortDTO sort;
    private int offset;
    private int pageNumber;
    private int pageSize;
    private boolean paged;
    private boolean unpaged;

    // Constructors, Getters, and Setters...
}
