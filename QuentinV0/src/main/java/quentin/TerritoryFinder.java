package quentin;

import java.util.ArrayList;
import java.util.List;


// per trovare il collegamento tra regioni vuote e non
public class TerritoryFinder{
    
    public static List<List<Point>> regions(Board board){
        int n = board.getSize();
        boolean[][] viste = new boolean[n][n];          // all'inizio sono tutte false
        List<List<Point>> regioni = new ArrayList<>();

        
        for (int r = 0; r < n; r++){
            for (int c = 0; c < n; c++){

                // salto le celle già viste e quelle con sopra una pietra
                if (viste[r][c] || !board.isEmpty(r, c)){
                    continue;
                }

                // cella vuota mai vista: comincia una nuova regione
                List<Point> regione = new ArrayList<>();
                List<Point> daVisitare = new ArrayList<>();
                daVisitare.add(new Point(r, c));
                viste[r][c] = true;

                
                while (!daVisitare.isEmpty()){
                    // prendo (e tolgo) l'ultima cella della lista
                    Point p = daVisitare.remove(daVisitare.size() - 1);
                    regione.add(p);

                    
                    for (Point v : board.orthogonalNeighbors(p.getRow(), p.getCol())){
                        if (board.isEmpty(v.getRow(), v.getCol()) && !viste[v.getRow()][v.getCol()]){
                            viste[v.getRow()][v.getCol()] = true;
                            daVisitare.add(v);
                        }
                    }
                }

                regioni.add(regione);
            }
        }

        return regioni;
    }

    // i territori: le regioni in cui OGNI cella tocca almeno 2 pietre
    public static List<Territory> territories(Board board){
        List<Territory> territori = new ArrayList<>();

        for (List<Point> regione : regions(board)){

            
            boolean eTerritorio = true;
            for (Point p : regione){
                int pietre = 0;
                for (Point v : board.orthogonalNeighbors(p.getRow(), p.getCol())){
                    if (!board.isEmpty(v.getRow(), v.getCol())){
                        pietre++;
                    }
                }
                if (pietre < 2){
                    eTerritorio = false;
                    break;      // basta una cella "larga" e la regione non è un territorio
                }
            }
            if (!eTerritorio){
                continue;       // passo alla regione successiva
            }

            // conto le pietre Nere o Biance Una sola volta
            int n = board.getSize();
            boolean[][] contata = new boolean[n][n];
            int nere = 0;
            int bianche = 0;
            for (Point p : regione){
                for (Point v : board.orthogonalNeighbors(p.getRow(), p.getCol())){
                    Stone s = board.Get(v.getRow(), v.getCol());
                    if (s != null && !contata[v.getRow()][v.getCol()]){
                        contata[v.getRow()][v.getCol()] = true;
                        if (s == Stone.BLACK){
                            nere++;
                        }
                        else{
                            bianche++;
                        }
                    }
                }
            }

            territori.add(new Territory(regione, nere, bianche));
        }

        return territori;
    }
}
