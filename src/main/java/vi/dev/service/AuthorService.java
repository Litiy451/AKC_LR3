package vi.dev.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vi.dev.entity.Author;
import vi.dev.repository.AuthorRepository;
import vi.dev.repository.BookRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<Author> findAll() {
        return authorRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Transactional(readOnly = true)
    public Author findById(Integer id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Автор не найден или уже удалён"));
    }

    @Transactional(readOnly = true)
    public long countBooks(Integer authorId) {
        return bookRepository.countByAuthorId(authorId);
    }

    /** Число книг по id автора; авторы без книг в карту не попадают. */
    @Transactional(readOnly = true)
    public Map<Integer, Long> countBooksByAuthor() {
        Map<Integer, Long> result = new HashMap<>();
        for (Object[] row : bookRepository.countGroupedByAuthor()) {
            result.put((Integer) row[0], (Long) row[1]);
        }
        return result;
    }

    public Author create(Author author) {
        author.setId(null);
        return authorRepository.saveAndFlush(author);
    }

    public Author update(Author author) {
        Author existing = findById(author.getId());
        existing.setFirstName(author.getFirstName());
        existing.setLastName(author.getLastName());
        existing.setBirthYear(author.getBirthYear());
        existing.setCountry(author.getCountry());
        return authorRepository.saveAndFlush(existing);
    }

    public void delete(Integer id) {
        authorRepository.delete(findById(id));
        authorRepository.flush();
    }
}
