package vi.dev.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

/**
 * JSON: {"books":[...]}; XML: &lt;books&gt;&lt;book/&gt;...&lt;/books&gt; (без двойной вложенности).
 * Для списка книг автора дополнительно заполнены {@code authorId} и {@code authorName}.
 */
@JacksonXmlRootElement(localName = "books")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record BookListDto(
        Integer authorId,
        String authorName,
        @JsonProperty("books")
        @JacksonXmlProperty(localName = "book")
        @JacksonXmlElementWrapper(useWrapping = false)
        List<BookDto> books) {
}
