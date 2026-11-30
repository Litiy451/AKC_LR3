package vi.dev.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vi.dev.entity.Author;
import vi.dev.entity.Book;
import vi.dev.service.AuthorService;
import vi.dev.service.BookService;

import javax.xml.transform.ErrorListener;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Реальные XML-ответы REST прогоняются через library.xsl; проверяются данные и ссылки навигации. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class XslTransformTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private BookService bookService;

    private Author author;
    private Book book;

    @BeforeEach
    void createData() {
        Author a = new Author();
        a.setFirstName("Иван");
        a.setLastName("Трансформов");
        a.setBirthYear(1985);
        a.setCountry("Россия");
        author = authorService.create(a);

        Book b = new Book();
        b.setTitle("Книга для XSL");
        b.setIsbn("XSL-0001");
        b.setPublishYear(2021);
        b.setPages(222);
        book = bookService.create(b, author.getId());
    }

    private String fetchXml(String uri) throws Exception {
        return mvc.perform(get(uri).accept(MediaType.APPLICATION_XML))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    /** Применяет library.xsl; любое предупреждение или ошибка преобразования проваливает тест. */
    private String transform(String xml) throws Exception {
        List<String> problems = new ArrayList<>();
        ErrorListener listener = new ErrorListener() {
            @Override
            public void warning(TransformerException e) {
                problems.add("warning: " + e.getMessageAndLocation());
            }

            @Override
            public void error(TransformerException e) {
                problems.add("error: " + e.getMessageAndLocation());
            }

            @Override
            public void fatalError(TransformerException e) throws TransformerException {
                throw e;
            }
        };
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setErrorListener(listener);
        ClassPathResource xsl = new ClassPathResource("static/xsl/library.xsl");
        Transformer transformer = factory.newTransformer(new StreamSource(xsl.getInputStream()));
        transformer.setErrorListener(listener);

        StringWriter html = new StringWriter();
        transformer.transform(new StreamSource(new StringReader(xml)), new StreamResult(html));
        assertTrue(problems.isEmpty(), problems.toString());
        return html.toString();
    }

    private static void assertContains(String html, String... fragments) {
        for (String fragment : fragments) {
            assertTrue(html.contains(fragment), "Нет «" + fragment + "» в:\n" + html);
        }
    }

    @Test
    void authorsList() throws Exception {
        String html = transform(fetchXml("/api/authors"));
        assertContains(html, "<html", "<table", "Трансформов", "Толстой",
                "href=\"/api/authors/" + author.getId() + "\"",
                "href=\"/api/authors/" + author.getId() + "/books\"",
                "href=\"/api/authors\"", "href=\"/api/books\"");
    }

    @Test
    void singleAuthor() throws Exception {
        String html = transform(fetchXml("/api/authors/" + author.getId()));
        assertContains(html, "Иван Трансформов", "1985", "Россия",
                "href=\"/api/authors/" + author.getId() + "/books\"",
                "href=\"/api/authors\"", "href=\"/api/books\"");
    }

    @Test
    void authorBooks() throws Exception {
        String html = transform(fetchXml("/api/authors/" + author.getId() + "/books"));
        assertContains(html, "Книги автора: Иван Трансформов", "Книга для XSL", "XSL-0001",
                "href=\"/api/books/" + book.getId() + "\"",
                "href=\"/api/authors/" + author.getId() + "\"",
                "href=\"/api/authors\"", "href=\"/api/books\"");
    }

    @Test
    void emptyAuthorBooksStillShowsAuthorInTitle() throws Exception {
        Author lonely = new Author();
        lonely.setFirstName("Пётр");
        lonely.setLastName("Безкнижный");
        lonely = authorService.create(lonely);
        String html = transform(fetchXml("/api/authors/" + lonely.getId() + "/books"));
        assertContains(html, "Книги автора: Пётр Безкнижный", "Книг пока нет",
                "href=\"/api/authors/" + lonely.getId() + "\"");
    }

    @Test
    void booksList() throws Exception {
        String html = transform(fetchXml("/api/books"));
        assertContains(html, "<h1>Книги</h1>", "<table", "Война и мир", "Лев Толстой", "Книга для XSL",
                "href=\"/api/books/" + book.getId() + "\"",
                "href=\"/api/authors\"", "href=\"/api/books\"");
    }

    @Test
    void singleBook() throws Exception {
        String html = transform(fetchXml("/api/books/" + book.getId()));
        assertContains(html, "Книга для XSL", "XSL-0001", "2021", "222", "Иван Трансформов",
                "href=\"/api/authors/" + author.getId() + "\"",
                "href=\"/api/authors\"", "href=\"/api/books\"");
    }

    @Test
    void errorPage() throws Exception {
        String html = transform(fetchXml("/api/books/999999"));
        assertContains(html, "Ошибка 404", "Книга не найдена", "href=\"/api/authors\"", "href=\"/api/books\"");
    }

    @Test
    void validationErrorPage() throws Exception {
        String xml = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/authors")
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<author><firstName></firstName></author>"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String html = transform(xml);
        assertContains(html, "Ошибка 400", "Ошибка валидации", "lastName: Фамилия обязательна");
    }
}
