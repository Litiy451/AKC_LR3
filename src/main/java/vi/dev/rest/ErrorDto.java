package vi.dev.rest;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

/** Тело ответа с ошибкой. XML: &lt;error&gt;&lt;status/&gt;&lt;message/&gt;&lt;details&gt;&lt;detail/&gt;...&lt;/details&gt;&lt;/error&gt;. */
@JacksonXmlRootElement(localName = "error")
public record ErrorDto(
        int status,
        String message,
        @JsonProperty("details")
        @JacksonXmlProperty(localName = "detail")
        @JacksonXmlElementWrapper(localName = "details")
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        List<String> details) {
}
