package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import edu.ntnu.iir.bidata.model.exception.InvalidShareInfoException;

/**
 * Test class for the Share class.
 * Tests both positive and negative scenarios for Share creation and validation.
 * @author Mahmoud Said Mahmoud Madhun
 * @author Eyob Mengsteab Berhane
 * @version 1.0
 */
public class ShareTest {
    
    private Stock testStock;
    private BigDecimal validQuantity;
    private BigDecimal validPrice;
    
    /**
     * Setup method to initialize test data before each test.
     */
    @BeforeEach
    public void setUp() {
        testStock = new Stock("Apple Inc.", "AAPL", List.of(new BigDecimal("150.00")));
        validQuantity = new BigDecimal("10.00");
        validPrice = new BigDecimal("150.00");
    }
    
    // ============ POSITIVE TESTS ============
    
    /**
     * Positive test: Create a Share with valid parameters.
     */
    @Test
    public void testCreateShareWithValidParameters() {
        Share share = new Share(testStock, validQuantity, validPrice);
        assertNotNull(share);
        assertEquals(testStock, share.getStock());
        assertEquals(validQuantity, share.getQuantity());
        assertEquals(validPrice, share.getPurchasePrice());
    }
    
    /**
     * Positive test: Create a Share with zero quantity.
     */
    @Test
    public void testCreateShareWithZeroQuantity() {
        Share share = new Share(testStock, BigDecimal.ZERO, validPrice);
        assertNotNull(share);
        assertEquals(BigDecimal.ZERO, share.getQuantity());
    }
    
    /**
     * Positive test: Create a Share with zero purchase price.
     */
    @Test
    public void testCreateShareWithZeroPrice() {
        Share share = new Share(testStock, validQuantity, BigDecimal.ZERO);
        assertNotNull(share);
        assertEquals(BigDecimal.ZERO, share.getPurchasePrice());
    }
    
    /**
     * Positive test: Create a Share with large quantity values.
     */
    @Test
    public void testCreateShareWithLargeQuantity() {
        BigDecimal largeQuantity = new BigDecimal("1000000.50");
        Share share = new Share(testStock, largeQuantity, validPrice);
        assertNotNull(share);
        assertEquals(largeQuantity, share.getQuantity());
    }
    
    /**
     * Positive test: Get stock from Share.
     */
    @Test
    public void testGetStock() {
        Share share = new Share(testStock, validQuantity, validPrice);
        assertEquals(testStock, share.getStock());
    }
    
    /**
     * Positive test: Get quantity from Share.
     */
    @Test
    public void testGetQuantity() {
        Share share = new Share(testStock, validQuantity, validPrice);
        assertEquals(validQuantity, share.getQuantity());
    }
    
    /**
     * Positive test: Get purchase price from Share.
     */
    @Test
    public void testGetPurchasePrice() {
        Share share = new Share(testStock, validQuantity, validPrice);
        assertEquals(validPrice, share.getPurchasePrice());
    }
    
    // ============ NEGATIVE TESTS ============
    
    /**
     * Negative test: Create a Share with null stock.
     * Should throw InvalidShareInfoException.
     */
    @Test
    public void testCreateShareWithNullStock() {
        assertThrows(InvalidShareInfoException.class, () -> {
            new Share(null, validQuantity, validPrice);
        });
    }
    
    /**
     * Negative test: Create a Share with null quantity.
     * Should throw InvalidShareInfoException.
     */
    @Test
    public void testCreateShareWithNullQuantity() {
        assertThrows(InvalidShareInfoException.class, () -> {
            new Share(testStock, null, validPrice);
        });
    }
    
    /**
     * Negative test: Create a Share with null purchase price.
     * Should throw InvalidShareInfoException.
     */
    @Test
    public void testCreateShareWithNullPrice() {
        assertThrows(InvalidShareInfoException.class, () -> {
            new Share(testStock, validQuantity, null);
        });
    }
    
    /**
     * Negative test: Create a Share with negative quantity.
     * Should throw InvalidShareInfoException.
     */
    @Test
    public void testCreateShareWithNegativeQuantity() {
        BigDecimal negativeQuantity = new BigDecimal("-5.00");
        assertThrows(InvalidShareInfoException.class, () -> {
            new Share(testStock, negativeQuantity, validPrice);
        });
    }
    
    /**
     * Negative test: Create a Share with negative purchase price.
     * Should throw InvalidShareInfoException.
     */
    @Test
    public void testCreateShareWithNegativePrice() {
        BigDecimal negativePrice = new BigDecimal("-100.00");
        assertThrows(InvalidShareInfoException.class, () -> {
            new Share(testStock, validQuantity, negativePrice);
        });
    }
    
    /**
     * Negative test: Create a Share with both negative quantity and price.
     * Should throw InvalidShareInfoException.
     */
    @Test
    public void testCreateShareWithBothNegativeValues() {
        BigDecimal negativeQuantity = new BigDecimal("-10.00");
        BigDecimal negativePrice = new BigDecimal("-50.00");
        assertThrows(InvalidShareInfoException.class, () -> {
            new Share(testStock, negativeQuantity, negativePrice);
        });
    }
    
    /**
     * Negative test: Create a Share with all invalid parameters (null and negative).
     * Should throw InvalidShareInfoException.
     */
    @Test
    public void testCreateShareWithAllInvalidParameters() {
        assertThrows(InvalidShareInfoException.class, () -> {
            new Share(null, null, null);
        });
    }
}
