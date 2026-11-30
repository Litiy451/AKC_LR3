package vi.dev.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Любой XML-ответ начинается с объявления XML и инструкции xml-stylesheet; JSON — без них. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class XmlStylesheetTest {

    private static final String XML_DECL = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
    private static final String STYLESHEET = "<?xml-stylesheet type=\"text/xsl\" href=\"/xsl/library.xsl\"?>";

    @Autowired
    private MockMvc mvc;

    private String xml(String uri) throws Exception {
        return mvc.perform(get(uri).accept(MediaType.APPLICATION_XML))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private void assertHasProlog(String body) {
        assertTrue(body.startsWith(XML_DECL), body);
        assertTrue(body.substring(XML_DECL.length()).stripLeading().startsWith(STYLESHEET), body);
    }

    @Test
    void listsAndSingleResourcesHaveStylesheet() throws Exception {
        for (String uri : new String[]{"/api/authors", "/api/authors/1", "/api/authors/1/books",
                "/api/books", "/api/books/1"}) {
            assertHasProlog(xml(uri));
        }
    }

    @Test
    void errorResponseHasStylesheet() throws Exception {
        assertHasProlog(xml("/api/books/999999"));
    }

    @Test
    void validationErrorHasStylesheet() throws Exception {
        String body = mvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<author><firstName></firstName></author>"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertHasProlog(body);
    }

    @Test
    void responseIsWellFormedAndContainsProcessingInstruction() throws Exception {
        String body = xml("/api/authors");
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        Node first = doc.getFirstChild();
        assertEquals(Node.PROCESSING_INSTRUCTION_NODE, first.getNodeType());
        assertEquals("xml-stylesheet", first.getNodeName());
        assertEquals("authors", doc.getDocumentElement().getNodeName());
    }

    @Test
    void jsonIsUntouched() throws Exception {
        String body = mvc.perform(get("/api/authors").accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertTrue(body.startsWith("{"), body);
        assertFalse(body.contains("xml-stylesheet"), body);
    }
}
