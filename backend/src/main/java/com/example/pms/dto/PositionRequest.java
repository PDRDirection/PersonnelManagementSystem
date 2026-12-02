package com.example.pms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PositionRequest {

    @NotBlank(message = "职位名称不能为空")
    @Size(max = 50, message = "职位名称过长")
    private String name;

    @Size(max = 200, message = "职位描述过长")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
