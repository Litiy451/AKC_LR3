package vi.dev.rest;

import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

/** JSON: {"authors":[...]}; XML: &lt;authors&gt;&lt;author/&gt;...&lt;/authors&gt; (без двойной вложенности). */
@JacksonXmlRootElement(localName = "authors")
public record AuthorListDto(
        @JsonProperty("authors")
        @JacksonXmlProperty(localName = "author")
        @JacksonXmlElementWrapper(useWrapping = false)
        List<AuthorDto> authors) {
}
