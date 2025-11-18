package com.research.assistant.entity;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResearchRequest {
    private String content;
    private String operation;

}
