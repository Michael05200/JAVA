package quentin;

public class Point{
    private int row;
    private int col;

    public Point(int a, int b){
        setRow(a);
        setCol(b);
    }

    private void setRow(int x){
        this.row = x;
    }

    public int getRow(){
        return row;
    }

    private void setCol(int y){
        this.col = y;
    }

    public int getCol(){
        return col;
    }

}



// TODO refactor (v2):
// - rinominare getRow()/getCol() in row()/col()      (nomi usati dai test)
// - aggiungere equals(Object) con @Override: uguali se stessa riga e colonna
// - aggiungere hashCode() coerente con equals         (vedi Objects.hash)
// - campi final e via i setter: immutabilità garantita dal compilatore
// - parametri del costruttore: row, col invece di a, b
// - toString() leggibile, es. "(2, 3)"
// - alternativa: sostituire tutta la classe con  record Point(int row, int col)