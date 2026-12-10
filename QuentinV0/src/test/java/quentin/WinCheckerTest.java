package quentin;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WinCheckerTest{

    @Test
    void ilNeroVinceCollegandoAltoEBasso(){
        Board board = Posizioni.crea(".B.",
                                     ".BW",
                                     "WBW");
        assertEquals(Stone.BLACK, WinChecker.winner(board, Stone.BLACK));
    }

    @Test
    void ilBiancoVinceCollegandoSinistraEDestra(){
        Board board = Posizioni.crea("B..",
                                     "WWW",
                                     ".B.");
        assertEquals(Stone.WHITE, WinChecker.winner(board, Stone.WHITE));
    }

    @Test
    void senzaCatenaCompletaNonVinceNessuno(){
        Board board = Posizioni.crea(".B.",
                                     ".B.",
                                     "...");
        assertNull(WinChecker.winner(board, Stone.BLACK));
    }
}
