package vi.dev.service;

public class DuplicateIsbnException extends BusinessException {

    public DuplicateIsbnException(String isbn) {
        super("Книга с ISBN " + isbn + " уже существует");
    }
}
