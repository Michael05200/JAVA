package quentin.Ai;

import java.util.Random;
import java.util.List;

import quentin.Game;
import quentin.Move;
import quentin.Point;


public class RandomStrategy implements Strategy{
    private Random random;

    public RandomStrategy(){
        this.random = new Random();
    }

    // Per testare le mosse (i.e seed 42)
    public RandomStrategy(Random random){
        this.random = random;
    }


    @Override
    public Move Choose(Game game){
        List<Point> mosse = game.legalMoves();

        // nessuna mossa legale: l'unica cosa permessa è passare
        if (mosse.isEmpty()){
            return Move.pass();
        }

        // scelgo una mossa a caso tra quelle legali
        Point scelta = mosse.get(random.nextInt(mosse.size()));
        return Move.place(scelta.getRow(), scelta.getCol());
    }

    // Livello di difficoltà a cui è collegato
    @Override
    public String name(){
        return "Facile";
    }
}