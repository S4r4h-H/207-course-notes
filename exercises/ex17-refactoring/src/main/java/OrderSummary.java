import java.util.Locale;

/**
 * Exercise (Chapter 13: Refactoring Techniques) — cleaning up a long method.
 *
 * <p>This exercise works differently from most of the others: <strong>the code
 * below is already correct and {@code OrderSummaryTest} already passes.</strong>
 * Your job is not to make a red test go green — it is to improve the
 * <em>structure</em> of {@link #summarize(String, String[], double[])} without
 * changing what it does. When you are finished, every test in
 * {@code OrderSummaryTest} must <strong>still pass</strong>. That is the whole
 * point of refactoring: behaviour is preserved, design improves.
 *
 * <p>Refactorings to apply (see the {@code // TODO} markers in the body):
 *
 * <ul>
 *   <li><em>Extract Method</em> (13.2) — the report-building block at the end is
 *       a separate job and belongs in its own method; so is the per-item line
 *       formatting.
 *   <li><em>Split Loop</em> (13.5) — one loop currently does two unrelated jobs
 *       (totalling prices and counting premium items). Split it into two loops,
 *       each doing one thing, then consider extracting each into its own method.
 *   <li><em>Slide Statements</em> (13.6) — several accumulator variables are
 *       declared far above the code that uses them. Slide each declaration down
 *       next to its first use so related code sits together.
 *   <li><em>Replace magic numbers with named constants</em> — {@code 0.13},
 *       {@code 200.0}, {@code 0.10} and {@code 100.0} appear as bare literals.
 *       Give each one a {@code private static final} constant with a name that
 *       explains it.
 * </ul>
 *
 * <p>You do not have to do this by hand: IntelliJ's automated Extract Method
 * (Ctrl+Alt+M on Windows/Linux, ⌥⌘M on macOS) will do most of the work — select
 * the statements, invoke it, and name the new method. "Introduce Constant"
 * (Ctrl+Alt+C / ⌥⌘C) handles the magic numbers.
 *
 * <p>Work in small steps and <strong>re-run the tests after every step</strong>.
 * If a step turns the tests red, undo it and try a smaller one. Edit only this
 * file — {@code OrderSummaryTest} is off limits.
 *
 * <p>Relevant reading: 13.2 Extract Method, 13.5 Split Loop, 13.6 Slide
 * Statements.
 */
public class OrderSummary {

    // >>> ADDED: named constants replacing the magic numbers (0.13, 200.0, 0.10, 100.0).
    private static final double PREMIUM_ITEM_THRESHOLD = 100.0;
    private static final double DISCOUNT_THRESHOLD = 200.0;
    private static final double DISCOUNT_RATE = 0.10;
    private static final double TAX_RATE = 0.13;
    // <<< ADDED

  /**
   * Builds a human-readable, multi-line summary of an order.
   *
   * <p>An order gets a 10% discount when its subtotal is more than $200, and tax
   * is then charged on the discounted amount. An item costing $100 or more counts
   * as a "premium" item.
   *
   * @param customer the customer's name
   * @param itemNames the name of each item, in order
   * @param itemPrices the price of each item, in the same order as {@code itemNames}
   * @return the formatted summary, with lines separated by {@code \n}
   */
  public static String summarize(String customer, String[] itemNames, double[] itemPrices) {
      // >>> REMOVED (Slide Statements, 13.6): these three declarations moved
      //     down into the helper methods where they're first used.
      // double subtotal = 0.0;
      // int premiumCount = 0;
      // double discount = 0.0;
      // <<< REMOVED

      // >>> CHANGED (Split Loop 13.5 + Extract Method 13.2): the single loop
      //     became two method calls, each with its own loop.
      double subtotal = calculateSubtotal(itemPrices);
      int premiumCount = countPremiumItems(itemPrices);
      // <<< CHANGED

      // >>> CHANGED: magic numbers replaced with constants.
      // double discount = (subtotal > 200.0) ? subtotal * 0.10 : 0.0;
      double discount = calculateDiscount(subtotal);
      // <<< CHANGED
      double taxable = subtotal - discount;
      // >>> CHANGED: 0.13 -> TAX_RATE
      double tax = taxable * TAX_RATE;
      // <<< CHANGED
      double total = taxable + tax;

// >>> CHANGED (Extract Method, 13.2): report building pulled out.
      return buildReport(customer, itemNames, itemPrices, premiumCount,
              subtotal, discount, tax, total);
      // <<< CHANGED
  }

    // >>> ADDED: extracted from the first half of the original single loop.
    private static double calculateSubtotal(double[] itemPrices) {
        // >>> MOVED (Slide Statements): was declared at top of summarize().
        double subtotal = 0.0;
        // <<< MOVED
        for (double price : itemPrices) {
            subtotal += price;
        }
        return subtotal;
    }
    // <<< ADDED

    // >>> ADDED: extracted from the second half of the original single loop.
    private static int countPremiumItems(double[] itemPrices) {
        // >>> MOVED (Slide Statements): was declared at top of summarize().
        int premiumCount = 0;
        // <<< MOVED
        for (double price : itemPrices) {
            // >>> CHANGED: 100.0 -> PREMIUM_ITEM_THRESHOLD
            if (price >= PREMIUM_ITEM_THRESHOLD) {
                // <<< CHANGED
                premiumCount++;
            }
        }
        return premiumCount;
    }
    // <<< ADDED

    // >>> ADDED: extracted from the discount if-block.
    private static double calculateDiscount(double subtotal) {
        // >>> CHANGED: 200.0 -> DISCOUNT_THRESHOLD, 0.10 -> DISCOUNT_RATE
        return subtotal > DISCOUNT_THRESHOLD ? subtotal * DISCOUNT_RATE : 0.0;
        // <<< CHANGED
    }
    // <<< ADDED

    // >>> ADDED: extracted from the original report-building block at the end.
    private static String buildReport(String customer, String[] itemNames, double[] itemPrices,
                                      int premiumCount, double subtotal, double discount,
                                      double tax, double total) {
        StringBuilder report = new StringBuilder();
        report.append("Order summary for ").append(customer).append("\n");
        report.append("----------------------\n");
        for (int i = 0; i < itemNames.length; i++) {
            // >>> CHANGED (Extract Method): per-item line pulled into formatItemLine().
            report.append(formatItemLine(itemNames[i], itemPrices[i]));
            // <<< CHANGED
        }
        report.append(String.format(Locale.US, "Items: %d\n", itemNames.length));
        report.append(String.format(Locale.US, "Premium items: %d\n", premiumCount));
        report.append(String.format(Locale.US, "Subtotal: $%.2f\n", subtotal));
        report.append(String.format(Locale.US, "Discount: $%.2f\n", discount));
        report.append(String.format(Locale.US, "Tax: $%.2f\n", tax));
        report.append(String.format(Locale.US, "Total: $%.2f", total));
        return report.toString();
    }
    // <<< ADDED

    // >>> ADDED: extracted per-item line formatting.
    private static String formatItemLine(String name, double price) {
        return String.format(Locale.US, "%s: $%.2f\n", name, price);
    }
    // <<< ADDED
}
