package quentin.Ai;

import java.util.ArrayDeque;
import java.util.Arrays;

import quentin.Stone;
import quentin.Board;
import quentin.Point;



public class Evaluator {
    public static final int INFINITY = 1000; // se nessun percorso disponibile 
    public static final int WIN = 1000000; // voto di un posizione vinta

    public static int Distance(Board board, Stone colore){
        int size = board.getSize();
        int[][] dist = new int[size][size];
        for (int[] riga: dist){
            Arrays.fill(riga, INFINITY);
        }
        ArrayDeque<Point> coda = new ArrayDeque<>();

        for (int i = 0; i < size; i++){
            int r;
            int c;
            if (colore == Stone.BLACK){
                r = 0;          // Nero: riga in alto
                c = i;
            }
            else{
                r = i;
                c = 0;          // Bianco: colonna a sinistra
            }

            Stone s = board.Get(r, c);
            if (s == colore.opponent()){
                continue;       // pietra avversaria: è un muro
            }

            int costo;
            if (s == colore){
                costo = 0;      // pietra mia: c'è già
            }
            else{
                costo = 1;      // cella vuota: devo metterci una pietra
            }

            dist[r][c] = costo;
            if (costo == 0){
                coda.addFirst(new Point(r, c));
            }
            else{
                coda.addLast(new Point(r, c));
            }
        }

        // Esploro le celle più vicine 
        while (!coda.isEmpty()){
            Point p = coda.pollFirst();

            for (Point v : board.orthogonalNeighbors(p.getRow(), p.getCol())){
                Stone s = board.Get(v.getRow(), v.getCol());
                if (s == colore.opponent()){
                    continue;   // muro
                }

                int costo;
                if (s == colore){
                    costo = 0;
                }
                else{
                    costo = 1;
                }

                int candidato = dist[p.getRow()][p.getCol()] + costo;
                if (candidato < dist[v.getRow()][v.getCol()]){
                    dist[v.getRow()][v.getCol()] = candidato;
                    if (costo == 0){
                        coda.addFirst(v);
                    }
                    else{
                        coda.addLast(v);
                    }
                }
            }
        }

        // il percorso più corto termina in una delle celle del bordo d'arrivo
        int migliore = INFINITY;
        for (int i = 0; i < size; i++){
            int r;
            int c;
            if (colore == Stone.BLACK){
                r = size - 1;   // Nero: arriva sulla riga in basso
                c = i;
            }
            else{
                r = i;
                c = size - 1;   // Bianco: arriva sulla colonna a destra
            }
            migliore = Math.min(migliore, dist[r][c]);
        }
        return migliore;
    }

    // Voto -> più alto è meglio è 
    // "mover" è chi ha appena mosso: serve solo se entrambi hanno completato la catena.
    public static int score(Board board, Stone me, Stone mover){
        int mia = Distance(board, me);
        int sua = Distance(board, me.opponent());

        if (mia == 0 && sua == 0){
            if (mover == me){
                return WIN;
            }
            return -WIN;
        }
        if (mia == 0){
            return WIN;
        }
        if (sua == 0){
            return -WIN;
        }
        return sua - mia;
    }

    
}
