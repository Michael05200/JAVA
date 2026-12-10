package quentin;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StoneTest{

    @Test
    void avversarioDelNeroEBianco(){
        // prepara
        Stone nero = Stone.BLACK;
        // agisci
        Stone risultato = nero.opponent();
        // verifica
        assertEquals(Stone.WHITE, risultato);
    }

    @Test
    void avversarioDelBiancoENero(){
        Stone bianco = Stone.WHITE;
        Stone risultato = bianco.opponent();
        assertEquals(Stone.BLACK, risultato);
    }
}
