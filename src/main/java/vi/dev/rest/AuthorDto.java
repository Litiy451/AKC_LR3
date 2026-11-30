package vi.dev.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

/** Представление автора. {@code id} и {@code booksCount} — только чтение (при записи игнорируются). */
@JacksonXmlRootElement(localName = "author")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthorDto(
        Integer id,
        @NotBlank(message = "Имя обязательно")
        @Size(max = 100, message = "Имя не длиннее 100 символов")
        String firstName,
        @NotBlank(message = "Фамилия обязательна")
        @Size(max = 100, message = "Фамилия не длиннее 100 символов")
        String lastName,
        @Min(value = 0, message = "Год рождения не может быть отрицательным")
        @Max(value = 2100, message = "Год рождения не может быть больше 2100")
        Integer birthYear,
        @Size(max = 100, message = "Страна не длиннее 100 символов")
        String country,
        Long booksCount) {
}
