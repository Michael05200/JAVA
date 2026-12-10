package quentin;


import java.util.ArrayList;
import java.util.List;

//le regole di Quentin: regola delle diagonali, mossa completa, mosse legali
public class Rules{

    // regola delle diagonali: due pietre dello stesso colore in diagonale
    // devono avere almeno un vicino ortogonale in comune dello stesso colore
    public static boolean diagonalRuleHolds(Board board){
        int n = board.getSize();

        for (int r = 0; r < n; r++){
            for (int c = 0; c < n; c++){
                Stone pietra = board.Get(r, c);
                if (pietra == null){
                    continue;       // cella vuota
                }

                for (Point d : board.diagonalNeighbors(r, c)){
                    // mi interessano solo le diagonali dello stesso colore
                    if (board.Get(d.getRow(), d.getCol()) != pietra){
                        continue;
                    }

                    // le due celle "ponte" che toccano entrambe le pietre
                    Stone ponte1 = board.Get(r, d.getCol());
                    Stone ponte2 = board.Get(d.getRow(), c);

                    if (ponte1 != pietra && ponte2 != pietra){
                        return false;   // nessun ponte dello stesso colore: regola violata
                    }
                }
            }
        }
        return true;
    }

    // prova una mossa: restituisce la scacchiera DOPO la mossa,
    // oppure null se la mossa non è legale. La scacchiera originale non viene mai toccata.
    public static Board play(Board board, int row, int col, Stone mover){
        if (!board.InBounds(row, col) || !board.isEmpty(row, col)){
            return null;
        }

        
        Board copia = board.copy();
        copia.Set(row, col, mover);

        
        List<Territory> territori = TerritoryFinder.territories(copia);
        for (Territory t : territori){
            Stone colore = t.fillColor(mover);
            for (Point p : t.getPoints()){
                copia.Set(p.getRow(), p.getCol(), colore);
            }
        }

        
        if (!diagonalRuleHolds(copia)){
            return null;
        }

        return copia;
    }

    // tutte le mosse legali per chi deve muovere
    public static List<Point> legalMoves(Board board, Stone mover){
        List<Point> mosse = new ArrayList<>();
        int n = board.getSize();

        for (int r = 0; r < n; r++){
            for (int c = 0; c < n; c++){
                if (play(board, r, c, mover) != null){
                    mosse.add(new Point(r, c));
                }
            }
        }
        return mosse;
    }

    // Trova la prima mossa legale
    public static boolean hasLegalMove(Board board, Stone mover){
        int n = board.getSize();

        for (int r = 0; r < n; r++){
            for (int c = 0; c < n; c++){
                if (play(board, r, c, mover) != null){
                    return true;
                }
            }
        }
        return false;
    }
}


