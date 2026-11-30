package vi.dev.rest;

import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.http.converter.xml.JacksonXmlHttpMessageConverter;
import tools.jackson.core.JsonGenerator;
import tools.jackson.dataformat.xml.XmlMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * XML-конвертер, который перед корневым элементом любого XML-ответа (включая ошибки) выводит
 * объявление XML и инструкцию {@code xml-stylesheet}, чтобы браузер применил XSL-преобразование.
 * JSON-конвертер не затрагивается.
 */
public class StylesheetXmlHttpMessageConverter extends JacksonXmlHttpMessageConverter {

    static final String PROLOG = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<?xml-stylesheet type=\"text/xsl\" href=\"/xsl/library.xsl\"?>\n";

    public StylesheetXmlHttpMessageConverter(XmlMapper xmlMapper) {
        super(xmlMapper);
        // Только application/xml и text/xml: иначе при Accept браузера (application/xhtml+xml)
        // ответ ушёл бы с типом xhtml+xml, и браузер не применил бы XSL.
        setSupportedMediaTypes(List.of(
                new MediaType("application", "xml", StandardCharsets.UTF_8),
                new MediaType("text", "xml", StandardCharsets.UTF_8)));
    }

    @Override
    protected void writePrefix(JsonGenerator generator, Object object) {
        try {
            generator.writeRaw(PROLOG);
        } catch (RuntimeException e) {
            throw new HttpMessageNotWritableException("Не удалось записать пролог XML", e);
        }
    }
}
