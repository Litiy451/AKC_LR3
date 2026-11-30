package vi.dev.rest;

import vi.dev.entity.Author;
import vi.dev.entity.Book;

import java.util.List;
import java.util.Map;

/** Преобразование сущностей в DTO и обратно. Поля «только чтение» из DTO не переносятся. */
final class DtoMapper {

    private DtoMapper() {
    }

    static AuthorDto toDto(Author author, long booksCount) {
        return new AuthorDto(author.getId(), author.getFirstName(), author.getLastName(),
                author.getBirthYear(), author.getCountry(), booksCount);
    }

    static AuthorListDto toDto(List<Author> authors, Map<Integer, Long> counts) {
        return new AuthorListDto(authors.stream()
                .map(a -> toDto(a, counts.getOrDefault(a.getId(), 0L)))
                .toList());
    }

    static Author toEntity(AuthorDto dto, Integer id) {
        Author author = new Author();
        author.setId(id);
        author.setFirstName(dto.firstName());
        author.setLastName(dto.lastName());
        author.setBirthYear(dto.birthYear());
        author.setCountry(dto.country());
        return author;
    }

    static BookDto toDto(Book book) {
        Author author = book.getAuthor();
        return new BookDto(book.getId(), book.getTitle(), book.getIsbn(), book.getPublishYear(),
                book.getPages(), author.getId(), author.getFullName());
    }

    static BookListDto toBookListDto(List<Book> books) {
        return new BookListDto(null, null, books.stream().map(DtoMapper::toDto).toList());
    }

    static BookListDto toBookListDto(Author author, List<Book> books) {
        return new BookListDto(author.getId(), author.getFullName(), books.stream().map(DtoMapper::toDto).toList());
    }

    static Book toEntity(BookDto dto, Integer id) {
        Book book = new Book();
        book.setId(id);
        book.setTitle(dto.title());
        book.setIsbn(dto.isbn());
        book.setPublishYear(dto.publishYear());
        book.setPages(dto.pages());
        return book;
    }
}
