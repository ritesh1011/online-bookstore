package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.Category;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired private BookRepository bookRepo;
    @Autowired private CategoryRepository catRepo;

    public List<Book> getAllBooks()            { return bookRepo.findAll(); }
    public List<Book> getAllBooksForAdmin()    { return bookRepo.findAllForAdmin(); }
    public Optional<Book> getById(Long id)    { return bookRepo.findById(id); }
    public List<Book> getFeatured(int limit)  { return bookRepo.findFeatured(limit); }
    public List<Book> getRelated(Long id, Integer catId, int limit) {
        return bookRepo.findRelated(id, catId, limit);
    }
    public List<Book> search(String kw, Integer catId, String sort) {
        return bookRepo.search(kw, catId, sort);
    }
    public List<Book> getByCategory(Integer catId) { return bookRepo.findByCategory(catId); }

    public List<Category> getAllCategories()       { return catRepo.findAll(); }
    public List<Category> getActiveCategories()    { return catRepo.findAllActive(); }
    public Optional<Category> getCategoryById(int id) { return catRepo.findById(id); }

    public long addBook(Book b) {
        if (b.getLanguage() == null || b.getLanguage().isBlank()) b.setLanguage("English");
        return bookRepo.save(b);
    }

    public void updateBook(Book b) { bookRepo.update(b); }
    public void toggleBook(Long id) { bookRepo.toggleActive(id); }
    public void updateStock(Long id, int qty) { bookRepo.updateStock(id, qty); }
    public int bookCount() { return bookRepo.count(); }

    public void addCategory(Category c) { catRepo.save(c); }
    public void updateCategory(Category c) { catRepo.update(c); }
    public void toggleCategory(Integer id) { catRepo.toggleActive(id); }
}
