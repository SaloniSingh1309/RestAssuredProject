package com.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

/**
 * POJO representing a Todo resource from JSONPlaceholder
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Todo {

    private Integer id;
    private Integer userId;
    private String title;
    private Boolean completed;
}
