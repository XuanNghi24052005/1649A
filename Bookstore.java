import java.util.*;

public class Bookstore {
    private final List<Book> catalog = new ArrayList<>();
    private final FIFOQueue<Order> intake = new FIFOQueue<>();
    private final List<Order> allOrders = new ArrayList<>();
    private final Stack<StockSnapshot> undoStack = new Stack<>();
    private int nextOrderId = 1001;

    private static class StockSnapshot {
        Book book;
        int oldStock;
        StockSnapshot(Book b, int s) { this.book = b; this.oldStock = s; }
    }

    public Bookstore() {
        seedCatalog();
    }

    private void seedCatalog() {
        catalog.add(new Book(1,  "Dune",                "Frank Herbert", 15.99, 8));
        catalog.add(new Book(2,  "1984",                "George Orwell",  9.99, 12));
        catalog.add(new Book(3,  "Foundation",          "Isaac Asimov",  12.49, 5));
        catalog.add(new Book(4,  "Brave New World",     "Aldous Huxley", 10.99, 7));
        catalog.add(new Book(5,  "The Hobbit",          "J.R.R. Tolkien",11.99, 10));
        catalog.add(new Book(6,  "Fahrenheit 451",      "Ray Bradbury",   8.99, 9));
        catalog.add(new Book(7,  "Neuromancer",         "William Gibson",14.49, 4));
        catalog.add(new Book(8,  "The Left Hand of Darkness","Ursula K. Le Guin", 13.99, 6));
        catalog.add(new Book(9,  "Snow Crash",          "Neal Stephenson",13.49, 3));
        catalog.add(new Book(10, "The Name of the Wind","Patrick Rothfuss",16.99, 2));
    }

    public List<Book> listBooks(String sortBy, String algo) {
        Comparator<Book> cmp;
        switch (sortBy.toLowerCase()) {
            case "author":
                cmp = Comparator.comparing((Book b) -> b.getAuthor().toLowerCase())
                                 .thenComparing(b -> b.getTitle().toLowerCase());
                break;
            case "price":
                cmp = Comparator.comparingDouble(Book::getPrice)
                                 .thenComparing(b -> b.getTitle().toLowerCase());
                break;
            case "stock":
                cmp = Comparator.comparingInt(Book::getStock)
                                 .thenComparing(b -> b.getTitle().toLowerCase());
                break;
            default:
                cmp = Comparator.comparing((Book b) -> b.getTitle().toLowerCase())
                                 .thenComparing(b -> b.getAuthor().toLowerCase());
        }

        switch (algo.toLowerCase()) {
            case "insertion": return Algorithms.insertionSort(catalog, cmp);
            case "selection": return Algorithms.selectionSort(catalog, cmp);
            case "quick":     return Algorithms.quickSort(catalog, cmp);
            default:          return Algorithms.mergeSort(catalog, cmp); // default merge
        }
    }

    
    public List<Book> searchBooksByAuthor(String authorKeyword) {
        String needle = authorKeyword.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : catalog) {
            if (b.getAuthor().toLowerCase().contains(needle)) {
                result.add(b);
            }
        }
        
        Comparator<Book> cmp = Comparator
            .comparing((Book x) -> x.getAuthor().toLowerCase())
            .thenComparing(x -> x.getTitle().toLowerCase());
        return Algorithms.mergeSort(result, cmp);
    }

    public boolean adjustStock(int bookId, int delta) {
        for (Book b : catalog) {
            if (b.getBookId() == bookId) {
                undoStack.push(new StockSnapshot(b, b.getStock()));
                int newStock = Math.max(0, b.getStock() + delta);
                b.setStock(newStock);
                return true;
            }
        }
        return false;
    }

    public boolean undoLastStockChange() {
        if (undoStack.isEmpty()) return false;
        StockSnapshot ss = undoStack.pop();
        ss.book.setStock(ss.oldStock);
        return true;
    }

    
    public Order placeOrder(String customerName, String shippingAddress, List<int[]> cart) {
        List<OrderLine> lines = new ArrayList<>();
        for (int[] pair : cart) {
            int bookId = pair[0], qty = pair[1];
            if (qty <= 0) throw new IllegalArgumentException("Quantity must be positive");
            Book book = findBook(bookId);
            if (book == null) throw new IllegalArgumentException("Book not found: " + bookId);
            lines.add(new OrderLine(book.getBookId(), book.getTitle(), qty, book.getPrice()));
        }
        Order order = new Order(nextOrderId++, customerName, shippingAddress, lines);
        intake.enqueue(order);
        allOrders.add(order);
        return order;
    }

    public Order processNextOrder() {
        if (intake.isEmpty()) return null;
        Order order = intake.dequeue();

       
        for (OrderLine li : order.getItems()) {
            Book b = findBook(li.getBookId());
            if (b.getStock() < li.getQuantity()) {
                order.setStatus(Order.Status.CANCELLED);
                return order;
            }
        }

       
        for (OrderLine li : order.getItems()) {
            Book b = findBook(li.getBookId());
            b.setStock(b.getStock() - li.getQuantity());
        }
        order.setStatus(Order.Status.CONFIRMED);
        return order;
    }

    public Order trackOrder(int orderId) {
        List<Order> sorted = Algorithms.mergeSort(allOrders, Comparator.comparingInt(Order::getOrderId));
        int idx = Algorithms.binarySearch(sorted, orderId, Order::getOrderId);
        if (idx == -1) return null;
        return sorted.get(idx);
    }

    public List<Order> getAllOrders() { return new ArrayList<>(allOrders); }

    public Book findBook(int id) {
        for (Book b : catalog) if (b.getBookId() == id) return b;
        return null;
    }
}
