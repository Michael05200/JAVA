package quentin.Ai;

import java.util.Random;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import quentin.Board;
import quentin.Game;
import quentin.Move;
import quentin.MoveResult;
import quentin.Posizioni;
import quentin.Stone;

class AiTest{

    @Test
    void laDistanzaDallaVittoriaContaLePietreMancanti(){
        // al Nero mancano 2 pietre (colonna 1), al Bianco 3 (riga 1)
        Board board = Posizioni.crea(".B..",
                                     "..W.",
                                     ".B..",
                                     "....");
        assertEquals(2, Evaluator.distance(board, Stone.BLACK));
        assertEquals(3, Evaluator.distance(board, Stone.WHITE));
    }

    @Test
    void lAiCasualeSceglieUnaMossaLegale(){
        Game game = new Game(5);
        Strategy ai = new RandomStrategy();
        Move mossa = ai.choose(game);
        assertEquals(MoveResult.OK, game.apply(mossa));
    }

    @Test
    void lAiMinimaxColgieLaVittoriaImmediata(){
        // il Nero ha la colonna 2 quasi completa: gli manca solo (4,2)
        Game game = new Game(5);
        game.play(0, 2);    // Nero
        game.play(0, 4);    // Bianco
        game.play(1, 2);    // Nero
        game.play(2, 4);    // Bianco
        game.play(2, 2);    // Nero
        game.play(4, 4);    // Bianco
        game.play(3, 2);    // Nero
        game.play(4, 0);    // Bianco

        Strategy ai = new MiniMaxStrategy("prova", 1, 1, new Random(1));
        Move mossa = ai.choose(game);
        assertEquals(4, mossa.getRow());
        assertEquals(2, mossa.getCol());
    }
}
