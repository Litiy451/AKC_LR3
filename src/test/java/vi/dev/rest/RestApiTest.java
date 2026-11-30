package vi.dev.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import vi.dev.entity.Author;
import vi.dev.entity.Book;
import vi.dev.service.AuthorService;
import vi.dev.service.BookService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

/** Тесты REST API на реальной БД; каждый тест откатывается. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RestApiTest {

    private static final String ISBN = "REST-0001";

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
        a.setLastName("Рестов");
        a.setBirthYear(1980);
        a.setCountry("Россия");
        author = authorService.create(a);

        Book b = new Book();
        b.setTitle("Книга для REST");
        b.setIsbn(ISBN);
        b.setPublishYear(2020);
        b.setPages(100);
        book = bookService.create(b, author.getId());
    }

    // ---------- JSON ----------

    @Test
    void jsonListAuthors() throws Exception {
        mvc.perform(get("/api/authors").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.authors.length()", greaterThanOrEqualTo(7)));
    }

    @Test
    void jsonGetAuthorHasBooksCount() throws Exception {
        mvc.perform(get("/api/authors/{id}", author.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(author.getId()))
                .andExpect(jsonPath("$.firstName").value("Иван"))
                .andExpect(jsonPath("$.lastName").value("Рестов"))
                .andExpect(jsonPath("$.booksCount").value(1));
    }

    @Test
    void jsonAuthorCrud() throws Exception {
        String location = mvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Анна\",\"lastName\":\"Новая\",\"birthYear\":1990,\"country\":\"Россия\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/authors/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.booksCount").value(0))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Анна\",\"lastName\":\"Изменённая\",\"birthYear\":1991}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Изменённая"))
                .andExpect(jsonPath("$.birthYear").value(1991));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location).accept(MediaType.APPLICATION_JSON)).andExpect(status().isNotFound());
    }

    @Test
    void jsonAuthorBooks() throws Exception {
        mvc.perform(get("/api/authors/{id}/books", author.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books", hasSize(1)))
                .andExpect(jsonPath("$.books[0].title").value("Книга для REST"))
                .andExpect(jsonPath("$.books[0].authorName").value("Иван Рестов"));
    }

    @Test
    void jsonBookCrud() throws Exception {
        String location = mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Новая книга\",\"isbn\":\"REST-0002\",\"publishYear\":2021,"
                                + "\"pages\":50,\"authorId\":" + author.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/books/")))
                .andExpect(jsonPath("$.authorName").value("Иван Рестов"))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(location).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новая книга"));

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Другое название\",\"isbn\":\"REST-0002\",\"authorId\":"
                                + author.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Другое название"));

        mvc.perform(get("/api/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books.length()", greaterThanOrEqualTo(14)));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location).accept(MediaType.APPLICATION_JSON)).andExpect(status().isNotFound());
    }

    @Test
    void defaultFormatIsJson() throws Exception {
        mvc.perform(get("/api/books/{id}", book.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    // ---------- XML ----------

    @Test
    void xmlListAuthorsHasNoDoubleNesting() throws Exception {
        mvc.perform(get("/api/authors").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/authors/author").nodeCount(greaterThanOrEqualTo(7)))
                .andExpect(xpath("/authors/author[1]/lastName").exists())
                .andExpect(xpath("/authors/authors").doesNotExist())
                .andExpect(xpath("/authors/author/author").doesNotExist());
    }

    @Test
    void xmlGetBook() throws Exception {
        mvc.perform(get("/api/books/{id}", book.getId()).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(xpath("/book/title").string("Книга для REST"))
                .andExpect(xpath("/book/isbn").string(ISBN))
                .andExpect(xpath("/book/authorId").string(String.valueOf(author.getId())))
                .andExpect(xpath("/book/authorName").string("Иван Рестов"));
    }

    @Test
    void xmlAuthorBooks() throws Exception {
        mvc.perform(get("/api/authors/{id}/books", author.getId()).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(xpath("/books/book").nodeCount(1))
                .andExpect(xpath("/books/book/title").string("Книга для REST"));
    }

    @Test
    void xmlAuthorCrud() throws Exception {
        String location = mvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<author><firstName>Пётр</firstName><lastName>Иксмлов</lastName>"
                                + "<birthYear>1975</birthYear><country>Россия</country></author>"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/authors/")))
                .andExpect(xpath("/author/lastName").string("Иксмлов"))
                .andExpect(xpath("/author/booksCount").string("0"))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<author><firstName>Пётр</firstName><lastName>Обновлённый</lastName></author>"))
                .andExpect(status().isOk())
                .andExpect(xpath("/author/lastName").string("Обновлённый"));

        mvc.perform(get(location).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(xpath("/author/lastName").string("Обновлённый"));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location).accept(MediaType.APPLICATION_XML)).andExpect(status().isNotFound());
    }

    @Test
    void xmlBookCrud() throws Exception {
        String location = mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<book><title>XML-книга</title><isbn>REST-0003</isbn><publishYear>2022</publishYear>"
                                + "<pages>77</pages><authorId>" + author.getId() + "</authorId></book>"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/books/")))
                .andExpect(xpath("/book/title").string("XML-книга"))
                .andExpect(xpath("/book/authorName").string("Иван Рестов"))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<book><title>XML-книга 2</title><isbn>REST-0003</isbn><authorId>"
                                + author.getId() + "</authorId></book>"))
                .andExpect(status().isOk())
                .andExpect(xpath("/book/title").string("XML-книга 2"));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location).accept(MediaType.APPLICATION_XML)).andExpect(status().isNotFound());
    }

    @Test
    void xmlRequestJsonResponse() throws Exception {
        mvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_JSON)
                        .content("<author><firstName>Смесь</firstName><lastName>Форматов</lastName></author>"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lastName").value("Форматов"));
    }

    // ---------- Ошибки ----------

    @Test
    void notFoundJson() throws Exception {
        mvc.perform(get("/api/authors/{id}", 999999).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void notFoundXml() throws Exception {
        mvc.perform(get("/api/books/{id}", 999999).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/error/status").string("404"))
                .andExpect(xpath("/error/message").exists());
    }

    @Test
    void authorBooksOfUnknownAuthorIs404() throws Exception {
        mvc.perform(get("/api/authors/{id}/books", 999999).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUnknownIs404() throws Exception {
        mvc.perform(delete("/api/books/{id}", 999999)).andExpect(status().isNotFound());
    }

    @Test
    void validationErrorJson() throws Exception {
        mvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"birthYear\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details", hasSize(3)));
    }

    @Test
    void validationErrorXml() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<book><title></title></book>"))
                .andExpect(status().isBadRequest())
                .andExpect(xpath("/error/status").string("400"))
                .andExpect(xpath("/error/details/detail").nodeCount(2))
                .andExpect(xpath("/error/details/details").doesNotExist());
    }

    @Test
    void malformedBodyIs400() throws Exception {
        mvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void nonNumericIdIs400() throws Exception {
        mvc.perform(get("/api/authors/abc").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownAuthorInBookIs400() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Сирота\",\"authorId\":999999}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateIsbnOnCreateIs409() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Дубликат\",\"isbn\":\"" + ISBN + "\",\"authorId\":"
                                + author.getId() + "}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString(ISBN)));
    }

    @Test
    void duplicateIsbnOnUpdateIs409Xml() throws Exception {
        Book other = new Book();
        other.setTitle("Вторая");
        other.setIsbn("REST-0009");
        other = bookService.create(other, author.getId());

        mvc.perform(put("/api/books/{id}", other.getId())
                        .contentType(MediaType.APPLICATION_XML).accept(MediaType.APPLICATION_XML)
                        .content("<book><title>Вторая</title><isbn>" + ISBN + "</isbn><authorId>"
                                + author.getId() + "</authorId></book>"))
                .andExpect(status().isConflict())
                .andExpect(xpath("/error/status").string("409"));
    }

    @Test
    void textXmlAcceptGivesXmlWithStylesheet() throws Exception {
        String body = mvc.perform(get("/api/authors").accept(MediaType.TEXT_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_XML))
                .andExpect(xpath("/authors/author").nodeCount(greaterThanOrEqualTo(7)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertTrue(body.contains("<?xml-stylesheet"), body);
    }

    @Test
    void textXmlContentTypeIsAccepted() throws Exception {
        mvc.perform(post("/api/authors")
                        .contentType(MediaType.TEXT_XML).accept(MediaType.TEXT_XML)
                        .content("<author><firstName>Текст</firstName><lastName>Иксмлов</lastName></author>"))
                .andExpect(status().isCreated())
                .andExpect(xpath("/author/lastName").string("Иксмлов"));
    }

    @Test
    void methodNotAllowedHasAllowHeader() throws Exception {
        mvc.perform(delete("/api/authors").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("GET")))
                .andExpect(header().string("Allow", containsString("POST")))
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void authorBooksCarryAuthorData() throws Exception {
        mvc.perform(get("/api/authors/{id}/books", author.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.authorId").value(author.getId()))
                .andExpect(jsonPath("$.authorName").value("Иван Рестов"));
        mvc.perform(get("/api/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.authorName").doesNotExist());
    }

    @Test
    void unsupportedContentTypeIs415() throws Exception {
        mvc.perform(post("/api/authors")
                        .contentType(MediaType.TEXT_PLAIN).accept(MediaType.APPLICATION_JSON)
                        .content("текст"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void unacceptableFormatIs406() throws Exception {
        mvc.perform(get("/api/authors").accept(MediaType.IMAGE_PNG))
                .andExpect(status().isNotAcceptable());
    }
}
