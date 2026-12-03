package org.example.springbootintro.dto.book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.example.springbootintro.annotations.StartWithUpper;

@Getter
@Setter
public class CreateBookRequestDto {
    @StartWithUpper
    @NotBlank
    private String title;

    @StartWithUpper
    @NotBlank
    private String author;

    @NotBlank
    @Size(min = 5)
    private String isbn;

    @NotNull
    @Min(0)
    private BigDecimal price;

    private String description;

    private String coverImage;

    @NotEmpty
    private List<Long> categoryIds;
}
