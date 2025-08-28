import java.util.ArrayList;
import java.util.List;

public class Order {
    public enum Status { PENDING, CONFIRMED, SHIPPED, CANCELLED }

    private final int orderId;
    private final String customerName;
    private final String shippingAddress;
    private final List<OrderLine> items;
    private Status status;

    public Order(int orderId, String customerName, String shippingAddress, List<OrderLine> items) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.shippingAddress = shippingAddress;
        this.items = new ArrayList<>(items);
        this.status = Status.PENDING;
    }

    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public String getShippingAddress() { return shippingAddress; }
    public List<OrderLine> getItems() { return new ArrayList<>(items); }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public double getTotal() {
        double sum = 0.0;
        for (OrderLine li : items) sum += li.getSubtotal();
        return sum;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Order #%d | %s | %s%n", orderId, customerName, status));
        sb.append(String.format("Ship to: %s%n", shippingAddress));
        sb.append("    Title                           Qty   Unit     Subtotal\n");
        sb.append("    ------------------------------  ---   -------  -------\n");
        for (OrderLine li : items) {
            sb.append(String.format("    %-30s  %-5d $%-7.2f $%-7.2f%n",
                li.getTitle(), li.getQuantity(), li.getUnitPrice(), li.getSubtotal()));
        }
        sb.append(String.format("Total: $%.2f%n", getTotal()));
        return sb.toString();
    }
}
