package edu.ntnu.iir.bidata.model;

import org.junit.jupiter.api.BeforeEach;

import java.math.BigDecimal;
import java.util.List;

public class SaleTest {

    private Player player;
    private Stock stock;
    private Share share;
    private final BigDecimal PRICE = new BigDecimal("100.00");
    private final BigDecimal QUANTITY = new BigDecimal("10");

    @BeforeEach
    void setUp() {
        player = new Player("TestUser", new BigDecimal("0.00"));
        List<BigDecimal> price = List.of(PRICE);
        stock = new Stock("AAPL", "Apple", price);
        share = new Share(stock, QUANTITY, PRICE);
    }

    //TODO: positive and negative test methods

}
