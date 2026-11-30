package vi.dev.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

/** Представление книги. {@code id} и {@code authorName} — только чтение (при записи игнорируются). */
@JacksonXmlRootElement(localName = "book")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record BookDto(
        Integer id,
        @NotBlank(message = "Название обязательно")
        @Size(max = 255, message = "Название не длиннее 255 символов")
        String title,
        @Size(max = 20, message = "ISBN не длиннее 20 символов")
        String isbn,
        @Min(value = 0, message = "Год издания не может быть отрицательным")
        @Max(value = 2100, message = "Год издания не может быть больше 2100")
        Integer publishYear,
        @Positive(message = "Число страниц должно быть положительным")
        Integer pages,
        @NotNull(message = "Автор не указан")
        Integer authorId,
        String authorName) {
}
