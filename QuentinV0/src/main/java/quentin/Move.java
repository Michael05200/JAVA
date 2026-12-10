package quentin;



// una decisione di un giocatore: mettere una pietra, passare, oppure scambiare i lati (pie rule)
public class Move{

    // i tre tipi di mossa possibili
    public enum Type{
        PLACE,  // metto una pietra in (row, col)
        PASS,   // passo il turno
        SWAP    // pie rule: il Bianco, al primo turno, scambia i lati
    }

    private Type type;
    private int row;   
    private int col;

    
    private Move(Type type, int row, int col){
        this.type = type;
        this.row = row;
        this.col = col;
    }

    public static Move place(int row, int col){
        return new Move(Type.PLACE, row, col);
    }

    public static Move pass(){
        return new Move(Type.PASS, -1, -1);
    }

    public static Move swap(){
        return new Move(Type.SWAP, -1, -1);
    }

    public Type getType(){
        return type;
    }

    public int getRow(){
        return row;
    }

    public int getCol(){
        return col;
    }
}