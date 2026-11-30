package vi.dev.rest;

import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

/** JSON: {"books":[...]}; XML: &lt;books&gt;&lt;book/&gt;...&lt;/books&gt; (без двойной вложенности). */
@JacksonXmlRootElement(localName = "books")
public record BookListDto(
        @JsonProperty("books")
        @JacksonXmlProperty(localName = "book")
        @JacksonXmlElementWrapper(useWrapping = false)
        List<BookDto> books) {
}
