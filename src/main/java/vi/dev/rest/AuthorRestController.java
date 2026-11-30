package vi.dev.rest;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import vi.dev.entity.Author;
import vi.dev.service.AuthorService;
import vi.dev.service.BookService;

import java.net.URI;

@RestController
@RequestMapping(path = "/api/authors",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE,
                MediaType.TEXT_XML_VALUE})
public class AuthorRestController {

    private final AuthorService authorService;
    private final BookService bookService;

    public AuthorRestController(AuthorService authorService, BookService bookService) {
        this.authorService = authorService;
        this.bookService = bookService;
    }

    @GetMapping
    public AuthorListDto list() {
        return DtoMapper.toDto(authorService.findAll(), authorService.countBooksByAuthor());
    }

    @GetMapping("/{id}")
    public AuthorDto get(@PathVariable Integer id) {
        Author author = authorService.findById(id);
        return DtoMapper.toDto(author, authorService.countBooks(id));
    }

    @GetMapping("/{id}/books")
    public BookListDto books(@PathVariable Integer id) {
        Author author = authorService.findById(id);
        return DtoMapper.toBookListDto(author, bookService.findByAuthorId(id));
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE,
            MediaType.TEXT_XML_VALUE})
    public ResponseEntity<AuthorDto> create(@Valid @RequestBody AuthorDto body) {
        Author created = authorService.create(DtoMapper.toEntity(body, null));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(DtoMapper.toDto(created, 0));
    }

    @PutMapping(path = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE,
            MediaType.TEXT_XML_VALUE})
    public AuthorDto update(@PathVariable Integer id, @Valid @RequestBody AuthorDto body) {
        Author updated = authorService.update(DtoMapper.toEntity(body, id));
        return DtoMapper.toDto(updated, authorService.countBooks(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        authorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
