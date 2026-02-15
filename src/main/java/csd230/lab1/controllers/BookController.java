package csd230.lab1.controllers;

import csd230.lab1.entities.BookEntity;
import csd230.lab1.entities.CartEntity;
import csd230.lab1.repositories.BookRepository;
import csd230.lab1.repositories.CartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Books", description = "Operations related to Book Management")
@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CartRepository cartRepository;

    @Operation(
            summary = "Get all books",
            description = "Returns the HTML view of the book list"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public String getAllBooks(Model model) {
        model.addAttribute("books", bookRepository.findAll());
        return "bookList";
    }

    @Operation(
            summary = "Get book by ID",
            description = "Displays details for a specific book"
    )
    @ApiResponse(responseCode = "200", description = "Book found and displayed")
    @ApiResponse(responseCode = "404", description = "Book not found")
    @GetMapping("/{id}")
    public String getBookById(@PathVariable Long id, Model model) {
        BookEntity book = bookRepository.findById(id).orElse(null);
        model.addAttribute("book", book);
        return "bookDetails";
    }

    @Operation(
            summary = "Show form to add a new book",
            description = "Displays the HTML form for creating a new book"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new BookEntity());
        return "addBook";
    }

    @Operation(
            summary = "Add a new book",
            description = "Saves a new book to the database"
    )
    @ApiResponse(responseCode = "302", description = "Book added and redirected to list")
    @PostMapping("/add")
    public String addBook(@ModelAttribute BookEntity book) {
        bookRepository.save(book);
        return "redirect:/books";
    }

    @Operation(
            summary = "Show form to edit a book",
            description = "Displays the HTML form for editing an existing book"
    )
    @ApiResponse(responseCode = "200", description = "Form displayed successfully")
    @ApiResponse(responseCode = "404", description = "Book not found")
    @GetMapping("/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        BookEntity book = bookRepository.findById(id).orElse(null);
        model.addAttribute("book", book);
        return "editBook";
    }

    @Operation(
            summary = "Edit an existing book",
            description = "Updates book details in the database"
    )
    @ApiResponse(responseCode = "302", description = "Book updated and redirected to list")
    @ApiResponse(responseCode = "404", description = "Book not found")
    @PostMapping("/edit/{id}")
    public String editBook(@PathVariable Long id, @ModelAttribute BookEntity updatedBook) {
        BookEntity existingBook = bookRepository.findById(id).orElse(null);

        if (existingBook != null) {
            existingBook.setAuthor(updatedBook.getAuthor());
            existingBook.setTitle(updatedBook.getTitle());
            existingBook.setPrice(updatedBook.getPrice());
            existingBook.setCopies(updatedBook.getCopies());
            bookRepository.save(existingBook);
        }

        return "redirect:/books";
    }

    @Operation(
            summary = "Delete a book",
            description = "Removes a book from the database and any carts containing it"
    )
    @ApiResponse(responseCode = "302", description = "Book deleted and redirected to list")
    @ApiResponse(responseCode = "404", description = "Book not found")
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        BookEntity book = bookRepository.findById(id).orElse(null);

        if (book != null) {
            for (CartEntity cart : book.getCarts()) {
                cart.getProducts().remove(book);
                cartRepository.save(cart);
            }
            bookRepository.deleteById(id);
        }

        return "redirect:/books";
    }
}