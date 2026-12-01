package src;

import java.util.List;

public interface CrudOperations<T> {
    void create(T item);
    List<T> readAll();
    boolean update(T item);
    boolean delete(T item);
    T findById(String id);
}
