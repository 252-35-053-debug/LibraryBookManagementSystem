package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import model.Book;
import service.BookService;

@SuppressWarnings("unused")
public class LibraryGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private BookService bookService = new BookService();

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Book ID", "Title", "Author", "ISBN", "Category", "Status"},
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable bookTable = new JTable(tableModel);

    private JTextField searchField = new JTextField();
    private JTextField idField = new JTextField();
    private JTextField titleField = new JTextField();
    private JTextField authorField = new JTextField();
    private JTextField isbnField = new JTextField();
    private JTextField categoryField = new JTextField();
    private JTextField statusField = new JTextField("Available");

    public LibraryGUI() {
        setTitle("Library Book Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JLabel heading = new JLabel(
                "LIBRARY BOOK MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search books"));
        searchPanel.add(
                new JLabel("Search by ID, title, author, ISBN or category:"),
                BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(heading);
        topPanel.add(searchPanel);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        centerPanel.add(new JScrollPane(bookTable));
        centerPanel.add(createFormPanel());
        add(centerPanel, BorderLayout.CENTER);

        add(createButtonPanel(), BorderLayout.SOUTH);

        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setRowHeight(24);

        bookTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedBook();
            }
        });

        searchField.addActionListener(event -> searchBooks());

        loadBooks(bookService.getAllBooks());
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Book information"));

        panel.add(new JLabel("Book ID:"));
        panel.add(idField);

        panel.add(new JLabel("Title:"));
        panel.add(titleField);

        panel.add(new JLabel("Author:"));
        panel.add(authorField);

        panel.add(new JLabel("ISBN:"));
        panel.add(isbnField);

        panel.add(new JLabel("Category:"));
        panel.add(categoryField);

        panel.add(new JLabel("Status (Available/Borrowed):"));
        panel.add(statusField);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();

        JButton addButton = new JButton("Add Book");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JButton clearButton = new JButton("Clear Form");

        addButton.addActionListener(event -> addBook());
        updateButton.addActionListener(event -> updateBook());
        deleteButton.addActionListener(event -> deleteBook());
        searchButton.addActionListener(event -> searchBooks());

        showAllButton.addActionListener(event -> {
            searchField.setText("");
            loadBooks(bookService.getAllBooks());
        });

        clearButton.addActionListener(event -> clearForm());

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(searchButton);
        panel.add(showAllButton);
        panel.add(clearButton);

        return panel;
    }

    private Book readForm() {
        String id = idField.getText().trim();
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String category = categoryField.getText().trim();
        String status = statusField.getText().trim();

        if (id.isEmpty() || title.isEmpty() || author.isEmpty()
                || isbn.isEmpty() || category.isEmpty() || status.isEmpty()) {
            throw new IllegalArgumentException("Please fill in all fields.");
        }

        if (!status.equalsIgnoreCase("Available")
                && !status.equalsIgnoreCase("Borrowed")) {
            throw new IllegalArgumentException(
                    "Status must be Available or Borrowed.");
        }

        return new Book(id, title, author, isbn, category, status);
    }

    private void addBook() {
        try {
            boolean added = bookService.addBook(readForm());

            if (!added) {
                showMessage("That Book ID already exists.");
                return;
            }

            loadBooks(bookService.getAllBooks());
            clearForm();
            showMessage("Book added successfully.");
        } catch (IllegalArgumentException exception) {
            showMessage(exception.getMessage());
        }
    }

    private void updateBook() {
        try {
            boolean updated = bookService.updateBook(readForm());

            if (!updated) {
                showMessage("Select an existing book first.");
                return;
            }

            loadBooks(bookService.getAllBooks());
            showMessage("Book updated successfully.");
        } catch (IllegalArgumentException exception) {
            showMessage(exception.getMessage());
        }
    }

    private void deleteBook() {
        String id = idField.getText().trim();

        if (id.isEmpty()) {
            showMessage("Select a book first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this book?",
                "Confirm delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            boolean deleted = bookService.deleteBook(id);

            if (deleted) {
                loadBooks(bookService.getAllBooks());
                clearForm();
                showMessage("Book deleted successfully.");
            } else {
                showMessage("Book was not found.");
            }
        }
    }

    private void searchBooks() {
        List<Book> results = bookService.searchBooks(searchField.getText());
        loadBooks(results);
    }

    private void loadBooks(List<Book> books) {
        tableModel.setRowCount(0);

        for (Book book : books) {
            tableModel.addRow(new Object[] {
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getCategory(),
                    book.getStatus()
            });
        }
    }

    private void showSelectedBook() {
        int row = bookTable.getSelectedRow();

        if (row < 0) {
            return;
        }

        idField.setText(tableModel.getValueAt(row, 0).toString());
        idField.setEditable(false);
        titleField.setText(tableModel.getValueAt(row, 1).toString());
        authorField.setText(tableModel.getValueAt(row, 2).toString());
        isbnField.setText(tableModel.getValueAt(row, 3).toString());
        categoryField.setText(tableModel.getValueAt(row, 4).toString());
        statusField.setText(tableModel.getValueAt(row, 5).toString());
    }

    private void clearForm() {
        idField.setText("");
        idField.setEditable(true);
        titleField.setText("");
        authorField.setText("");
        isbnField.setText("");
        categoryField.setText("");
        statusField.setText("Available");
        bookTable.clearSelection();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}