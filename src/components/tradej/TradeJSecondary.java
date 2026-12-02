package components.tradej;

/**
 * Layered implementations of the secondary methods for TradeJ. All journal
 * operations use kernel and Standard methods.
 *
 * @author Baihan Chen
 */
public abstract class TradeJSecondary implements TradeJ {

    /**
     * Multiplier for converting a fraction to a percentage.
     */
    private static final double PERCENT = 100.0;

    /**
     * Multiplier used to combine trade results in a hash code.
     */
    private static final int HASH_MULTIPLIER = 31;

    @Override
    public long totalProfit() {
        TradeJ temporary = this.newInstance();
        long total = 0;

        while (this.length() > 0) {
            int profit = this.removeLastTrade();
            total += profit;
            temporary.addTrade(profit);
        }

        while (temporary.length() > 0) {
            this.addTrade(temporary.removeLastTrade());
        }

        return total;
    }

    @Override
    public int winningTrades() {
        TradeJ temporary = this.newInstance();
        int wins = 0;

        while (this.length() > 0) {
            int profit = this.removeLastTrade();
            if (profit > 0) {
                wins++;
            }
            temporary.addTrade(profit);
        }

        while (temporary.length() > 0) {
            this.addTrade(temporary.removeLastTrade());
        }

        return wins;
    }

    @Override
    public double winRate() {
        assert this.length() > 0 : "Violation of: this.length() > 0";

        return PERCENT * this.winningTrades() / this.length();
    }

    /**
     * Reports the trade results from oldest to newest. The journal is
     * preserved.
     *
     * @return the results in square brackets, separated by commas
     */
    @Override
    public String toString() {
        TradeJ temporary = this.newInstance();
        StringBuilder result = new StringBuilder("[");

        while (this.length() > 0) {
            temporary.addTrade(this.removeLastTrade());
        }

        while (temporary.length() > 0) {
            int profit = temporary.removeLastTrade();
            result.append(profit);

            if (temporary.length() > 0) {
                result.append(", ");
            }

            this.addTrade(profit);
        }

        result.append("]");
        return result.toString();
    }

    /**
     * Reports whether obj is a TradeJ with the same ordered results. Both
     * journals are preserved.
     *
     * @param obj
     *            the object to compare with this journal
     * @return true if obj is a TradeJ with the same results in the same order
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof TradeJ)) {
            return false;
        }
        TradeJ other = (TradeJ) obj;
        if (this.length() != other.length()) {
            return false;
        }

        /*
         * Lengths are equal, so compare the results one pair at a time. The
         * loop always runs to the end (no early return) so that both journals
         * can be fully restored afterward.
         */
        boolean result = true;
        TradeJ temporaryThis = this.newInstance();
        TradeJ temporaryOther = other.newInstance();

        while (this.length() > 0) {
            int thisProfit = this.removeLastTrade();
            int otherProfit = other.removeLastTrade();

            if (thisProfit != otherProfit) {
                result = false;
            }

            temporaryThis.addTrade(thisProfit);
            temporaryOther.addTrade(otherProfit);
        }

        while (temporaryThis.length() > 0) {
            this.addTrade(temporaryThis.removeLastTrade());
            other.addTrade(temporaryOther.removeLastTrade());
        }

        return result;
    }

    /**
     * Reports a hash code based on the ordered trade results. The journal is
     * preserved.
     *
     * @return a hash code consistent with equals
     */
    @Override
    public int hashCode() {
        TradeJ temporary = this.newInstance();
        int result = 1;

        while (this.length() > 0) {
            temporary.addTrade(this.removeLastTrade());
        }

        while (temporary.length() > 0) {
            int profit = temporary.removeLastTrade();
            result = HASH_MULTIPLIER * result + profit;
            this.addTrade(profit);
        }

        return result;
    }
}