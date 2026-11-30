package vi.dev.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vi.dev.entity.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Integer> {

    @Query("SELECT b FROM Book b JOIN FETCH b.author ORDER BY b.title")
    List<Book> findAllWithAuthor();

    @Query("SELECT b FROM Book b JOIN FETCH b.author WHERE b.id = :id")
    Optional<Book> findByIdWithAuthor(@Param("id") Integer id);

    @Query("SELECT b FROM Book b JOIN FETCH b.author WHERE b.author.id = :authorId ORDER BY b.title")
    List<Book> findByAuthorIdWithAuthor(@Param("authorId") Integer authorId);

    @Query("SELECT b.author.id, COUNT(b) FROM Book b GROUP BY b.author.id")
    List<Object[]> countGroupedByAuthor();

    long countByAuthorId(Integer authorId);

    boolean existsByIsbnAndIdNot(String isbn, Integer id);

    boolean existsByIsbn(String isbn);
}
