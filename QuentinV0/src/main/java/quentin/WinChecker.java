package quentin;

import java.util.ArrayList;
import java.util.List;


// controlla se qualcuno ha vinto
public class WinChecker{

    public static boolean hasWon(Board board, Stone colore){
        int n = board.getSize();
        boolean[][] viste = new boolean[n][n];
        List<Point> daVisitare = new ArrayList<>();

        
        for (int i = 0; i < n; i++){
            int r;
            int c;
            if (colore == Stone.BLACK){
                r = 0;          // riga in alto
                c = i;
            }
            else{
                r = i;
                c = 0;          // colonna a sinistra
            }

            if (board.Get(r, c) == colore){
                viste[r][c] = true;
                daVisitare.add(new Point(r, c));
            }
        }

        
        while (!daVisitare.isEmpty()){
            Point p = daVisitare.remove(daVisitare.size() - 1);

           
            if (colore == Stone.BLACK && p.getRow() == n - 1){
                return true;
            }
            if (colore == Stone.WHITE && p.getCol() == n - 1){
                return true;
            }

            for (Point v : board.orthogonalNeighbors(p.getRow(), p.getCol())){
                if (board.Get(v.getRow(), v.getCol()) == colore && !viste[v.getRow()][v.getCol()]){
                    viste[v.getRow()][v.getCol()] = true;
                    daVisitare.add(v);
                }
            }
        }

        return false;
    }

    
    
    public static Stone winner(Board board, Stone mover){
        if (hasWon(board, mover)){
            return mover;
        }
        if (hasWon(board, mover.opponent())){
            return mover.opponent();
        }
        return null;
    }

    // per vedienziare la catena vincente
    // Lista vuota se "colore" non ha vinto.
    public static List<Point> winningChain(Board board, Stone colore){
        int n = board.getSize();
        boolean[][] viste = new boolean[n][n];
        List<Point> catena = new ArrayList<>();

        // parto da ogni pietra del bordo di partenza non ancora vista
        for (int i = 0; i < n; i++){
            int r;
            int c;
            if (colore == Stone.BLACK){
                r = 0;
                c = i;
            }
            else{
                r = i;
                c = 0;
            }
            if (board.Get(r, c) != colore || viste[r][c]){
                continue;
            }

            // raccolgo tutto il gruppo collegato a questa pietra
            List<Point> gruppo = new ArrayList<>();
            List<Point> daVisitare = new ArrayList<>();
            daVisitare.add(new Point(r, c));
            viste[r][c] = true;
            boolean toccaBordoOpposto = false;

            while (!daVisitare.isEmpty()){
                Point p = daVisitare.remove(daVisitare.size() - 1);
                gruppo.add(p);
                if (colore == Stone.BLACK && p.getRow() == n - 1){
                    toccaBordoOpposto = true;
                }
                if (colore == Stone.WHITE && p.getCol() == n - 1){
                    toccaBordoOpposto = true;
                }
                for (Point v : board.orthogonalNeighbors(p.getRow(), p.getCol())){
                    if (board.Get(v.getRow(), v.getCol()) == colore && !viste[v.getRow()][v.getCol()]){
                        viste[v.getRow()][v.getCol()] = true;
                        daVisitare.add(v);
                    }
                }
            }

            // il gruppo collega i due bordi: fa parte della catena vincente
            if (toccaBordoOpposto){
                catena.addAll(gruppo);
            }
        }
        return catena;
    }


}



