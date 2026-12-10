package quentin;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RulesTest{

    @Test
    void giocareSuUnaCellaOccupataEIllegale(){
        Board board = Posizioni.crea("...",
                                     ".B.",
                                     "...");
        assertNull(Rules.play(board, 1, 1, Stone.WHITE));
    }

    @Test
    void ilBucoCircondatoSiRiempie(){
        Board board = Posizioni.crea(".B.",
                                     "B.B",
                                     "...");
        Board dopo = Rules.play(board, 2, 1, Stone.BLACK);
        assertEquals(Stone.BLACK, dopo.Get(1, 1));     // il centro si è riempito di nero
    }

    @Test
    void diagonaleSenzaPonteEIllegale(){
        Board board = Posizioni.crea("W....",
                                     ".....",
                                     ".....",
                                     ".....",
                                     ".....");
        assertNull(Rules.play(board, 1, 1, Stone.WHITE));
    }

    @Test
    void ilRiempimentoPuoCreareIlPonte(){
        // la cella (0,1) diventa un territorio bianco e fa da ponte: la mossa è legale
        Board board = Posizioni.crea("W.B",
                                     "...",
                                     "...");
        Board dopo = Rules.play(board, 1, 1, Stone.WHITE);
        assertEquals(Stone.WHITE, dopo.Get(0, 1));
    }

    @Test
    void laScacchieraOriginaleNonVieneToccata(){
        Board board = new Board(3);
        Rules.play(board, 1, 1, Stone.BLACK);
        assertNull(board.Get(1, 1));
    }
}
