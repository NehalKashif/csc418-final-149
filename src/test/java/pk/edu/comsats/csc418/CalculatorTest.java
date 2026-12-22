package pk.edu.comsats.csc418;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CalculatorTest {

    @Test
    void scoreUsesPersonalFormula() {
        Calculator calculator = new Calculator();

        assertEquals(6, calculator.score(0));
        assertEquals(13, calculator.score(1));
        assertEquals(41, calculator.score(5));
    }
}
