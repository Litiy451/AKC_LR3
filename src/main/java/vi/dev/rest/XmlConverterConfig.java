package vi.dev.rest;

import org.springframework.boot.http.converter.autoconfigure.ServerHttpMessageConvertersCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import tools.jackson.dataformat.xml.XmlMapper;

/** Подменяет стандартный Jackson XML-конвертер на {@link StylesheetXmlHttpMessageConverter}. */
@Configuration(proxyBeanMethods = false)
public class XmlConverterConfig {

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    ServerHttpMessageConvertersCustomizer stylesheetXmlConverterCustomizer(XmlMapper xmlMapper) {
        return builder -> builder.withXmlConverter(new StylesheetXmlHttpMessageConverter(xmlMapper));
    }
}
