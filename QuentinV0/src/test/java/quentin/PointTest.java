package quentin;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PointTest{

    @Test
    void memorizzaLaRiga(){
        Point p = new Point(2, 5);
        assertEquals(2, p.getRow());
    }

    @Test
    void memorizzaLaColonna(){
        Point p = new Point(2, 5);
        assertEquals(5, p.getCol());
    }
}
