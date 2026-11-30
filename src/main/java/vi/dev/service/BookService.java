package vi.dev.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vi.dev.entity.Author;
import vi.dev.entity.Book;
import vi.dev.repository.AuthorRepository;
import vi.dev.repository.BookRepository;

import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookRepository.findAllWithAuthor();
    }

    @Transactional(readOnly = true)
    public Book findById(Integer id) {
        return bookRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new NotFoundException("Книга не найдена или уже удалена"));
    }

    @Transactional(readOnly = true)
    public List<Book> findByAuthorId(Integer authorId) {
        if (!authorRepository.existsById(authorId)) {
            throw new NotFoundException("Автор не найден или уже удалён");
        }
        return bookRepository.findByAuthorIdWithAuthor(authorId);
    }

    public Book create(Book book, Integer authorId) {
        book.setId(null);
        book.setAuthor(requireAuthor(authorId));
        normalizeIsbn(book);
        checkIsbnUnique(book);
        return saveAndFlush(book);
    }

    public Book update(Book book, Integer authorId) {
        Book existing = findById(book.getId());
        Author author = requireAuthor(authorId);
        normalizeIsbn(book);
        checkIsbnUnique(book);
        existing.setTitle(book.getTitle());
        existing.setIsbn(book.getIsbn());
        existing.setPublishYear(book.getPublishYear());
        existing.setPages(book.getPages());
        existing.setAuthor(author);
        return saveAndFlush(existing);
    }

    public void delete(Integer id) {
        bookRepository.delete(findById(id));
        bookRepository.flush();
    }

    private Book saveAndFlush(Book book) {
        try {
            return bookRepository.saveAndFlush(book);
        } catch (DataIntegrityViolationException e) {
            // гонка: другой запрос успел занять ISBN между проверкой и записью
            if (book.getIsbn() != null) {
                throw new DuplicateIsbnException(book.getIsbn());
            }
            throw e;
        }
    }

    private Author requireAuthor(Integer authorId) {
        if (authorId == null) {
            throw new BusinessException("Автор не указан");
        }
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new BusinessException("Выбранный автор не найден или уже удалён"));
    }

    private void normalizeIsbn(Book book) {
        String isbn = book.getIsbn();
        if (isbn != null) {
            isbn = isbn.trim();
            book.setIsbn(isbn.isEmpty() ? null : isbn);
        }
    }

    private void checkIsbnUnique(Book book) {
        String isbn = book.getIsbn();
        if (isbn == null) {
            return;
        }
        boolean taken = book.getId() == null
                ? bookRepository.existsByIsbn(isbn)
                : bookRepository.existsByIsbnAndIdNot(isbn, book.getId());
        if (taken) {
            throw new DuplicateIsbnException(isbn);
        }
    }
}
