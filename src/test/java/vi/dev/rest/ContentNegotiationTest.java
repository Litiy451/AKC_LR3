package vi.dev.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

/** Браузер получает XML (для XSL), клиент без Accept (curl) — JSON. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ContentNegotiationTest {

    private static final String BROWSER_ACCEPT =
            "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";

    @Autowired
    private MockMvc mvc;

    @Test
    void browserGetsXml() throws Exception {
        for (String uri : new String[]{"/api/authors", "/api/authors/1", "/api/authors/1/books",
                "/api/books", "/api/books/1"}) {
            mvc.perform(get(uri).header("Accept", BROWSER_ACCEPT))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
        }
    }

    @Test
    void browserGetsXmlError() throws Exception {
        mvc.perform(get("/api/books/999999").header("Accept", BROWSER_ACCEPT))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/error/status").string("404"));
    }

    @Test
    void noAcceptGetsJson() throws Exception {
        mvc.perform(get("/api/authors"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.authors").isArray());
    }

    @Test
    void wildcardAcceptGetsJson() throws Exception {
        mvc.perform(get("/api/books/1").header("Accept", "*/*"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void noAcceptErrorIsJson() throws Exception {
        mvc.perform(get("/api/books/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void explicitJsonWinsOverBrowserDefaults() throws Exception {
        mvc.perform(get("/api/authors").header("Accept", "application/json, application/xml;q=0.5"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }
}
