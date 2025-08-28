import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Bookstore app = new Bookstore();
        while (true) {
            clear();
            System.out.println("================================================");
            System.out.println("Console Bookstore | Main Menu (Java)");
            System.out.println("================================================");
            System.out.println("1) View all books");
            System.out.println("2) Place an order");
            System.out.println("3) Process next order (admin)");
            System.out.println("4) Track an order");
            System.out.println("5) List all orders");
            System.out.println("6) Undo last stock change (admin)");
            System.out.println("7) Search books by author");
            System.out.println("0) Exit");
            System.out.print("\nChoose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    handleViewBooks(app);
                    pause();
                    break;
                case "2":
                    handlePlaceOrder(app);
                    pause();
                    break;
                case "3":
                    Order processed = app.processNextOrder();
                    if (processed == null) {
                        System.out.println("No orders in intake queue.");
                    } else {
                        System.out.println(processed);
                        System.out.println(processed.getStatus() == Order.Status.CONFIRMED
                           ? "Result: CONFIRMED and stock deducted."
                           : "Result: CANCELLED due to insufficient stock.");
                    }
                    pause();
                    break;
                case "4":
                    System.out.print("Enter Order ID: ");
                    int oid = readIntOrMinusOne();
                    if (oid < 0) { System.out.println("Invalid order id."); pause(); break; }
                    Order found = app.trackOrder(oid);
                    System.out.println(found == null ? "Order not found." : found.toString());
                    pause();
                    break;
                case "5":
                    List<Order> orders = app.getAllOrders();
                    if (orders.isEmpty()) {
                        System.out.println("No orders yet.");
                    } else {
                        List<Order> asc = Algorithms.insertionSort(orders, Comparator.comparingInt(Order::getOrderId));
                        Collections.reverse(asc);
                        for (Order o : asc) System.out.println(o);
                    }
                    pause();
                    break;
                case "6":
                    boolean ok = app.undoLastStockChange();
                    System.out.println(ok ? "Undo successful." : "Nothing to undo.");
                    pause();
                    break;
              case "7":
                 System.out.print("Enter author keyword: ");
                 String akey = sc.nextLine().trim();
                 List<Book> byAuthor = app.searchBooksByAuthor(akey);
                  if (byAuthor.isEmpty()) {
                System.out.println("No books found for that author keyword.");
                  } else {
                 printBooks(byAuthor);
                }
               pause();
               break;
                case "0":
                    System.out.println("Goodbye!");
                    return; 
                default:
                    System.out.println("Unknown choice.");
                    pause();
            }
        }
    }

    private static void handleViewBooks(Bookstore app) {
        System.out.println("\nSort by: [1] Title  [2] Author  [3] Price  [4] Stock (default 1)");
        String s = sc.nextLine().trim();
        String sortBy = switch (s) {
            case "2" -> "author";
            case "3" -> "price";
            case "4" -> "stock";
            default -> "title";
        };
        System.out.println("Algorithm: [1] Insertion  [2] Selection  [3] Merge  [4] Quick (default 3)");
        String a = sc.nextLine().trim();
        String algo = switch (a) {
            case "1" -> "insertion";
            case "2" -> "selection";
            case "4" -> "quick";
            default -> "merge";
        };
        List<Book> books = app.listBooks(sortBy, algo);
        printBooks(books);
    }

    private static void handlePlaceOrder(Bookstore app) {
        System.out.print("Customer name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) name = "Guest";
        System.out.print("Shipping address: ");
        String addr = sc.nextLine().trim();
        if (addr.isEmpty()) addr = "Unknown";

        List<int[]> cart = new ArrayList<>();
        while (true) {
            printBooks(app.listBooks("title", "merge"));
            System.out.print("Add book by ID (or blank to finish): ");
            String bidStr = sc.nextLine().trim();
            if (bidStr.isEmpty()) break;
            int bid;
            try {
                bid = Integer.parseInt(bidStr);
            } catch (Exception e) {
                System.out.println("Invalid id."); continue;
            }
            System.out.print("Quantity: ");
            int qty = readIntOrMinusOne();
            if (qty <= 0) { System.out.println("Quantity must be positive."); continue; }
            cart.add(new int[]{bid, qty});
        }
        if (cart.isEmpty()) {
            System.out.println("No items added. Order cancelled.");
            return;
        }
        try {
            Order order = app.placeOrder(name, addr, cart);
            System.out.println("Order placed and added to intake queue.");
            System.out.println(order);
        } catch (Exception e) {
            System.out.println("Failed to place order: " + e.getMessage());
        }
    }
    
    private static void printBooks(List<Book> books) {
        System.out.println("\nID  Title                           Author                   Price   Stock");
        System.out.println("--  ------------------------------  -----------------------  ------  -----");
        for (Book b : books) {
            System.out.printf("%-3d %-30s %-23s $%-6.2f %-5d%n",
                b.getBookId(), b.getTitle(), b.getAuthor(), b.getPrice(), b.getStock());
        }
    }

    private static int readIntOrMinusOne() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (Exception e) { return -1; }
    }

    private static void clear() {
        System.out.println("\n\n");
    }
    private static void pause() {
        System.out.print("\nPress ENTER to continue...");
        sc.nextLine();
    }
}
