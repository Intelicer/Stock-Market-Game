package edu.ntnu.iir.bidata.model.calculator;

import java.math.BigDecimal;

import edu.ntnu.iir.bidata.model.Share;

/**
 * Calculator for sale transactions.
 * Computes gross amount, commission, tax, and total for a sale.
 * <p>
 * This class uses the latest price from the stock's price history (the last element in the price list)
 * for all sale calculations. The purchase price and quantity are taken from the provided Share object.
 * </p>
 */
public class SaleCalculator implements TransactionCalculator {

    private BigDecimal purchasePrice;
    private BigDecimal salesPrice;
    private BigDecimal quantity;

    private static final BigDecimal COMISSION_RATE = new BigDecimal("0.01");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.30");

    /**
     * Constructs a SaleCalculator using the provided Share.
     * Initializes purchase price, sales price (using the latest price from the stock's price list),
     * and quantity from the share.
     * @param share the Share object containing sale details
     */
    public SaleCalculator(Share share) {
        if (share == null){
            throw new NullPointerException("Share cant be null.");
        }
        this.purchasePrice = share.getPurchasePrice();
        this.salesPrice = share.getStock().getSalesPrice();
        this.quantity = share.getQuantity();
    }

    /**
     * Calculates the gross amount for the sale (sales price × quantity).
     * @return the gross amount as a BigDecimal
     */
    @Override
    public BigDecimal calculateGross() {
        return salesPrice.multiply(quantity);
    }

    /**
     * Calculates the commission fee for the sale.
     * @return the commission amount as a BigDecimal
     */
    @Override
    public BigDecimal calculateCommission() {
        return calculateGross().multiply(COMISSION_RATE);
    }

    /**
     * Calculates the tax for the sale, based on gain.
     * @return the tax amount as a BigDecimal
     */
    @Override
    public BigDecimal calculateTax() {
        BigDecimal cost = purchasePrice.multiply(quantity);
        BigDecimal netProceedsBeforeTax = calculateGross().subtract(calculateCommission());
        BigDecimal gain = netProceedsBeforeTax.subtract(cost);

        if (gain.compareTo(BigDecimal.ZERO) > 0) {
            return gain.multiply(TAX_RATE);
        }
        return BigDecimal.ZERO;
    }

    /**
     * Calculates the total proceeds from the sale (gross - commission - tax).
     * @return the total amount as a BigDecimal
     */
    @Override
    public BigDecimal calculateTotal() {
        return calculateGross().subtract(calculateCommission()).subtract(calculateTax());
    }
}
