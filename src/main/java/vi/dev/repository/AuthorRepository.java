package vi.dev.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vi.dev.entity.Author;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Integer> {

    List<Author> findAllByOrderByLastNameAscFirstNameAsc();
}
