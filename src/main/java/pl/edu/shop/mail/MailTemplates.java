package pl.edu.shop.mail;

import pl.edu.shop.order.domain.Order;

public final class MailTemplates {
    private MailTemplates() {}

    public static String orderConfirmationHtml(Order order) {
        return """
      <html>
        <body>
          <h2>Dziękujemy za zamówienie #%d</h2>
          <p>Status: %s</p>
          <p>Suma: %s</p>
        </body>
      </html>
    """.formatted(order.getId(), order.getStatus().name(), order.getFinalTotal().toPlainString());
    }
}
