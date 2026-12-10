package quentin;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest{

    @Test
    void cominciaIlNero(){
        Game game = new Game(5);
        assertEquals(Stone.BLACK, game.getCurrent());
    }

    @Test
    void dopoUnaMossaValidaToccaAlBianco(){
        Game game = new Game(5);
        MoveResult risultato = game.play(2, 2);
        assertEquals(MoveResult.OK, risultato);
        assertEquals(Stone.WHITE, game.getCurrent());
    }

    @Test
    void unaCellaOccupataNonFaPassareIlTurno(){
        Game game = new Game(5);
        game.play(2, 2);                            // Nero
        MoveResult risultato = game.play(2, 2);     // il Bianco prova sulla stessa cella
        assertEquals(MoveResult.OCCUPIED, risultato);
        assertEquals(Stone.WHITE, game.getCurrent());
    }

    @Test
    void nonSiPuoPassareSeCiSonoMosseLegali(){
        Game game = new Game(5);
        assertFalse(game.pass());
    }

    @Test
    void pieRuleIlBiancoPuoScambiareSoloAlPrimoTurno(){
        Game game = new Game(5);
        game.play(1, 1);                            // prima mossa del Nero
        assertTrue(game.canSwap());                 // ora il Bianco può scambiare
        assertTrue(game.swapSides());
        assertEquals(Stone.WHITE, game.getCurrent());  // il turno resta al Bianco
        assertEquals(1, game.playerIndex(Stone.BLACK)); // ma il Nero ora è del giocatore 2
        assertFalse(game.canSwap());                // e non si può scambiare due volte
    }
}
