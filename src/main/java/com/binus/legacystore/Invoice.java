package com.binus.legacystore;

public class Invoice {

    public String generateInvoice(Order order, Customer customer) {
        StringBuilder sb = new StringBuilder();

        sb.append("====================================================\n");
        sb.append("                LEGACY STORE                       \n");
        sb.append("         Jl. Kemanggisan Ilir III No. 45            \n");
        sb.append("              Jakarta Barat 11480                   \n");
        sb.append("           Phone: (021) 1234-5678                   \n");
        sb.append("           NPWP: 01.234.567.8-901.000               \n");
        sb.append("====================================================\n");
        sb.append("                   INVOICE                          \n");
        sb.append("====================================================\n");

        sb.append("Invoice #: INV-").append(order.getOrderId()).append("\n");
        sb.append("Date: ").append(order.getOrderDate()).append("\n");
        sb.append("\n");
        sb.append("Bill To:\n");
        sb.append("  ").append(customer.name).append("\n");
        sb.append("  ").append(customer.email).append("\n");
        sb.append("  ").append(customer.phoneNumber).append("\n");
        sb.append("\n");
        sb.append("Shipping Address:\n");
        sb.append("  ").append(customer.getAddress().getStreet()).append("\n");
        sb.append("  ").append(customer.getAddress().getCity()).append(", ").append(customer.getAddress().getPostalCode()).append("\n");
        sb.append("  ").append(customer.getAddress().getCountry()).append("\n");
        sb.append("----------------------------------------------------\n");

        if (customer.customerType == CustomerType.VIP) {
            sb.append(">>> VIP CUSTOMER <<<\n");
        } else if (customer.customerType == CustomerType.MEMBER) {
            sb.append(">>> MEMBER <<<\n");
        } else if (customer.customerType == CustomerType.CORPORATE) {
            sb.append(">>> CORPORATE CUSTOMER <<<\n");
            if (customer.taxId != null) {
                sb.append("Tax ID: ").append(customer.taxId).append("\n");
            }
        }

        sb.append("\n");
        sb.append(String.format("%-30s %5s %12s %12s\n", "Item", "Qty", "Unit Price", "Subtotal"));
        sb.append("----------------------------------------------------\n");
        for (OrderItem item : order.getItems()) {
            String name = item.getProductName();
            if (name.length() > 28) {
                name = name.substring(0, 28);
            }
            sb.append(String.format("%-30s %5d %12.2f %12.2f\n",
                name, item.getQuantity(), item.getUnitPrice(), item.getSubtotal()));
        }
        sb.append("----------------------------------------------------\n");

        sb.append(String.format("%-49s %12.2f\n", "Subtotal:", order.getSubtotal()));
        if (order.getDiscount() > 0) {
            sb.append(String.format("%-49s %12.2f\n", "Discount:", -order.getDiscount()));
        }
        sb.append(String.format("%-49s %12.2f\n", "Shipping:", order.getShipping()));
        sb.append(String.format("%-49s %12.2f\n", "Tax (11%):", order.getTax()));
        sb.append("====================================================\n");
        sb.append(String.format("%-49s %12.2f\n", "TOTAL (IDR):", order.getTotal()));
        sb.append("====================================================\n");

        sb.append("Payment Method: ").append(order.getPaymentType()).append("\n");
        sb.append("Shipping Method: ").append(order.getShippingMethod()).append("\n");
        sb.append("Status: ").append(order.getStatus()).append("\n");

        if (order.isGift()) {
            sb.append("\n*** GIFT ORDER ***\n");
            sb.append("Gift Message: ").append(order.getGiftMessage()).append("\n");
        }

        sb.append("\n");
        sb.append("Thank you for your business!\n");
        sb.append("====================================================\n");

        return sb.toString();
    }

    public String generateReceipt(Order order, Customer customer) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("                LEGACY STORE                       \n");
        sb.append("         Jl. Kemanggisan Ilir III No. 45            \n");
        sb.append("              Jakarta Barat 11480                   \n");
        sb.append("====================================================\n");
        sb.append("                  RECEIPT                          \n");
        sb.append("====================================================\n");
        sb.append("Receipt #: RCP-").append(order.getOrderId()).append("\n");
        sb.append("Date: ").append(order.getOrderDate()).append("\n");
        sb.append("Customer: ").append(customer.name).append("\n");
        sb.append("----------------------------------------------------\n");
        for (OrderItem item : order.getItems()) {
            sb.append(item.getProductName())
              .append(" x").append(item.getQuantity())
              .append(" = Rp ").append(item.getSubtotal()).append("\n");
        }
        sb.append("----------------------------------------------------\n");
        sb.append("TOTAL: Rp ").append(order.getTotal()).append("\n");
        sb.append("Payment: ").append(order.getPaymentType()).append("\n");
        sb.append("====================================================\n");
        sb.append("Thank you!\n");
        return sb.toString();
    }
}
