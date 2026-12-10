package quentin.Ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import quentin.Board;
import quentin.Game;
import quentin.Move;
import quentin.Point;
import quentin.Rules;
import quentin.Stone;

// MiniMaxStrategy
// depth = quante mosse guarda avanti, beam = quante mosse candidate considera a ogni livello
public class MiniMaxStrategy implements Strategy{

    // una mossa possibile, con la scacchiera che ne risulta e il suo voto
    private static class Figlio{
        Point mossa;
        Board board;
        int voto;

        Figlio(Point mossa, Board board, int voto){
            this.mossa = mossa;
            this.board = board;
            this.voto = voto;
        }
    }

    private String nome;
    private int depth;
    private int beam;
    private Random random;

    public MiniMaxStrategy(String nome, int depth, int beam, Random random){
        if (depth < 1 || beam < 1){
            throw new IllegalArgumentException("depth e beam devono essere almeno 1");
        }
        this.nome = nome;
        this.depth = depth;
        this.beam = beam;
        this.random = random;
    }

    @Override
    public String name(){
        return nome;
    }

    @Override
    public Move Choose(Game game){
        Board board = game.getBoard();
        Stone me = game.getCurrent();

        
        if (game.canSwap() && neroVicinoAlCentro(board)){
            return Move.swap();
        }

        
        if (scacchieraVuota(board)){
            return apertura(board);
        }

        
        List<Figlio> figli = espandi(board, me, me);
        if (figli.isEmpty()){
            return Move.pass();         // nessuna mossa legale: devo passare
        }
        figli.sort((a, b) -> Integer.compare(b.voto, a.voto));

        // se una mossa vince subito, la gioco
        if (figli.get(0).voto == Evaluator.WIN){
            return Move.place(figli.get(0).mossa.getRow(), figli.get(0).mossa.getCol());
        }

        // guardo avanti: per ogni mossa candidata -> cosa succede se l'avversario risponde al meglio
        int quante = figli.size();
        if (depth > 1){
            quante = Math.min(figli.size(), beam + 2);
        }

        int valoreMigliore = Integer.MIN_VALUE;
        List<Figlio> migliori = new ArrayList<>();
        for (int i = 0; i < quante; i++){
            Figlio f = figli.get(i);
            int valore;
            if (depth == 1){
                valore = f.voto;
            }
            else{
                valore = minimax(f.board, me.opponent(), depth - 1,
                                 Integer.MIN_VALUE, Integer.MAX_VALUE, me);
            }

            if (valore > valoreMigliore){
                valoreMigliore = valore;
                migliori.clear();
                migliori.add(f);
            }
            else if (valore == valoreMigliore){
                migliori.add(f);
            }
        }

        //  tra le mosse ugualmente buone ne scelgo una a caso (così non gioca sempre uguale)
        Figlio scelto = migliori.get(random.nextInt(migliori.size()));
        return Move.place(scelto.mossa.getRow(), scelto.mossa.getCol());
    }

    
    // Quando tocca a me prendo il massimo, quando tocca all'avversario il minimo.
    private int minimax(Board board, Stone tocca, int restanti, int alfa, int beta, Stone me){
        boolean toccaAMe = (tocca == me);
        List<Figlio> figli = espandi(board, tocca, me);

        // chi deve muovere non ha mosse legali: passa
        if (figli.isEmpty()){
            if (restanti <= 1){
                return Evaluator.score(board, me, tocca);
            }
            return minimax(board, tocca.opponent(), restanti - 1, alfa, beta, me);
        }

        
        int votoVittoria;
        if (toccaAMe){
            votoVittoria = Evaluator.WIN;
        }
        else{
            votoVittoria = -Evaluator.WIN;
        }
        for (Figlio f : figli){
            if (f.voto == votoVittoria){
                if (toccaAMe){
                    return votoVittoria + restanti;
                }
                return votoVittoria - restanti;
            }
        }

        // ordino le mosse: le più promettenti per chi muove vanno per prime
        if (toccaAMe){
            figli.sort((a, b) -> Integer.compare(b.voto, a.voto));   // dal voto più alto
        }
        else{
            figli.sort((a, b) -> Integer.compare(a.voto, b.voto));   // dal voto più basso
        }

        // ultimo livello: basta il voto della mossa migliore
        if (restanti == 1){
            return figli.get(0).voto;
        }

        // guardo solo le "beam" mosse migliori
        int quante = Math.min(beam, figli.size());
        int valore;
        if (toccaAMe){
            valore = Integer.MIN_VALUE;
        }
        else{
            valore = Integer.MAX_VALUE;
        }

        for (int i = 0; i < quante; i++){
            int v = minimax(figli.get(i).board, tocca.opponent(), restanti - 1, alfa, beta, me);

            if (toccaAMe){
                valore = Math.max(valore, v);
                alfa = Math.max(alfa, valore);
            }
            else{
                valore = Math.min(valore, v);
                beta = Math.min(beta, valore);
            }

            // potatura alfa-beta: le mosse rimaste non possono cambiare la scelta
            if (alfa >= beta){
                break;
            }
        }
        return valore;
    }

    
    private List<Figlio> espandi(Board board, Stone tocca, Stone me){
        List<Figlio> figli = new ArrayList<>();
        int n = board.getSize();

        for (int r = 0; r < n; r++){
            for (int c = 0; c < n; c++){
                if (!board.isEmpty(r, c)){
                    continue;
                }
                Board nuova = Rules.play(board, r, c, tocca);
                if (nuova != null){
                    int voto = Evaluator.score(nuova, me, tocca);
                    figli.add(new Figlio(new Point(r, c), nuova, voto));
                }
            }
        }
        return figli;
    }

    
    private boolean neroVicinoAlCentro(Board board){
        int n = board.getSize();
        int centro = n / 2;
        int raggio = n / 4;

        for (int r = 0; r < n; r++){
            for (int c = 0; c < n; c++){
                if (board.Get(r, c) == Stone.BLACK
                        && Math.abs(r - centro) <= raggio
                        && Math.abs(c - centro) <= raggio){
                    return true;
                }
            }
        }
        return false;
    }

    // prima mossa: una casella non centrale e non sul bordo, così la pie rule ha senso
    private Move apertura(Board board){
        int n = board.getSize();
        int centro = n / 2;
        List<Point> candidate = new ArrayList<>();

        for (int r = 1; r < n - 1; r++){
            for (int c = 1; c < n - 1; c++){
                boolean lontanaDalCentro = Math.abs(r - centro) > n / 4 || Math.abs(c - centro) > n / 4;
                if (lontanaDalCentro){
                    candidate.add(new Point(r, c));
                }
            }
        }

        
        if (candidate.isEmpty()){
            return Move.place(random.nextInt(n), random.nextInt(n));
        }
        Point p = candidate.get(random.nextInt(candidate.size()));
        return Move.place(p.getRow(), p.getCol());
    }

    private boolean scacchieraVuota(Board board){
        int n = board.getSize();
        for (int r = 0; r < n; r++){
            for (int c = 0; c < n; c++){
                if (!board.isEmpty(r, c)){
                    return false;
                }
            }
        }
        return true;
    }
}