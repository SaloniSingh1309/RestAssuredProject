package com.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

/**
 * POJO representing a Comment resource from JSONPlaceholder
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {

    private Integer id;
    private Integer postId;
    private String name;
    private String email;
    private String body;
}
