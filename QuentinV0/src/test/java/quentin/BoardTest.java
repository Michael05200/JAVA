package quentin;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest{

    @Test
    void unaScacchieraNuovaEVuota(){
        Board board = new Board(3);
        for (int r = 0; r < 3; r++){
            for (int c = 0; c < 3; c++){
                assertTrue(board.isEmpty(r, c));
            }
        }
    }

    @Test
    void setPoiGetRestituisceLaStessaPietra(){
        Board board = new Board(5);
        board.Set(2, 3, Stone.BLACK);
        assertEquals(Stone.BLACK, board.Get(2, 3));
    }

    @Test
    void setConNullSvuotaLaCella(){
        Board board = new Board(5);
        board.Set(1, 1, Stone.WHITE);
        board.Set(1, 1, null);
        assertNull(board.Get(1, 1));
    }

    @Test
    void getFuoriDallaScacchieraLanciaEccezione(){
        Board board = new Board(3);
        // assertThrows: "eseguendo questo codice mi aspetto questa eccezione"
        assertThrows(IndexOutOfBoundsException.class, () -> board.Get(3, 0));
    }

    @Test
    void dimensioneZeroLanciaEccezione(){
        assertThrows(IllegalArgumentException.class, () -> new Board(0));
    }

    @Test
    void laCopiaEIndipendenteDallOriginale(){
        Board originale = new Board(3);
        Board copia = originale.copy();
        copia.Set(0, 0, Stone.BLACK);
        assertNull(originale.Get(0, 0));    // l'originale non è cambiato
    }

    @Test
    void lAngoloHaDueViciniOrtogonaliEUnoDiagonale(){
        Board board = new Board(3);
        List<Point> ortogonali = board.orthogonalNeighbors(0, 0);
        List<Point> diagonali = board.diagonalNeighbors(0, 0);
        assertEquals(2, ortogonali.size());
        assertEquals(1, diagonali.size());
    }
}
