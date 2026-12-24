
package edu.sst.volunteershifthub.dto;

import java.util.List;

public class VolunteerShiftPageResponse {

    //Records returned on the current page
    private List<VolunteerShiftResponse> content;

    //Current page number (zero-based)
    private Integer page;

    //Number of records requested per page
    private Integer size;

    //Total number of matching records across all pages
    private Long totalElements;

    //Total number of pages
    private Integer totalPages;

    //Indicates whether this is the first page
    private boolean first;

    //Indicates whether this is the last page
    private boolean last;

    //Constructor to initialize the complete pagination response
    public VolunteerShiftPageResponse(
            List<VolunteerShiftResponse> content,
            Integer page,
            Integer size,
            Long totalElements,
            Integer totalPages,
            boolean first,
            boolean last) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = first;
        this.last = last;
    }

    // NEW: Getters for JSON serialization.

    public List<VolunteerShiftResponse> getContent() {
        return content;
    }

    public Integer getPage() {
        return page;
    }

    public Integer getSize() {
        return size;
    }

    public Long getTotalElements() {
        return totalElements;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public boolean isLast() {
        return last;
    }
}
