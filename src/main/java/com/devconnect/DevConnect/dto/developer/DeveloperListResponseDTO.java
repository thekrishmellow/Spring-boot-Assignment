package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Response DTO wrapping a collection of DeveloperResponseDTO objects with result count.
 */
public class DeveloperListResponseDTO {

    private int count;
    private List<DeveloperResponseDTO> developers;

    public DeveloperListResponseDTO() {
    }

    public DeveloperListResponseDTO(List<DeveloperResponseDTO> developers) {
        this.developers = developers;
        this.count = developers == null ? 0 : developers.size();
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<DeveloperResponseDTO> getDevelopers() {
        return developers;
    }

    public void setDevelopers(List<DeveloperResponseDTO> developers) {
        this.developers = developers;
        this.count = developers == null ? 0 : developers.size();
    }
}
