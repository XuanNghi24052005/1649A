public class OrderLine {
    private final int bookId;
    private final String title;
    private final int quantity;
    private final double unitPrice;

    public OrderLine(int bookId, String title, int quantity, double unitPrice) {
        this.bookId = bookId;
        this.title = title;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getSubtotal() { return quantity * unitPrice; }
}
