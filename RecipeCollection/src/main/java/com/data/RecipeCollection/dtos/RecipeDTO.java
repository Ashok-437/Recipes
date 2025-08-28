package com.data.RecipeCollection.dtos;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeDTO {
    private Long id;
    private String title;
    private String cuisine;
    private Float rating;
    private Integer prepTime;
    private Integer cookTime;
    private Integer totalTime;
    private String description;
    private String nutrients; // raw JSON string
    private Integer calories;
    private String serves;
}
