package vi.dev.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vi.dev.entity.Author;
import vi.dev.repository.AuthorRepository;

import java.util.List;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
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
