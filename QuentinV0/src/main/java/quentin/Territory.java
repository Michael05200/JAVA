package quentin;

import java.util.List;

// un territorio: una regione in cui ogni cella tocca almeno 2 pietre
public class Territory{
    private List<Point> points;     // le celle vuote del territorio
    private int blackStones;        // pietre nere attorno (ognuna contata una volta)
    private int whiteStones;        // pietre bianche attorno (ognuna contata una volta)

    public Territory(List<Point> points, int blackStones, int whiteStones){
        this.points = points;
        this.blackStones = blackStones;
        this.whiteStones = whiteStones;
    }

    public List<Point> getPoints(){
        return points;
    }

    public int getBlackStones(){
        return blackStones;
    }

    public int getWhiteStones(){
        return whiteStones;
    }

    // colore con cui riempire: vince la maggioranza,
    // in caso di parità si usa l'avversario di chi ha appena mosso
    public Stone fillColor(Stone mover){
        if (blackStones > whiteStones){
            return Stone.BLACK;
        }
        else if (whiteStones > blackStones){
            return Stone.WHITE;
        }
        else{
            return mover.opponent();
        }
    }
}