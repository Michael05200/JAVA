package quentin;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;


// punto per creare la tavola

public class Board{
    private int[][] tavola;
    private int size;

    public Board(int size){
        if (size <= 0){
            throw new IllegalArgumentException("la dimensione non può essere minore di zero o zero");
        }
        else{
            setSize(size);
            this.tavola = new int[size][size];
        }
    }

    private void setSize(int a){
        this.size = a;
    }

    public int getSize(){
        return size;
    }

    public int[][] getTavola(){
        return ToMakeCopy();
    }

    public boolean isEmpty(int row, int col){
        boolean value = true;
        if(tavola[row][col] == 0){
            value = true;
        }
        else{
            value = false;
        }

        return value;
    }

    public boolean InBounds(int row, int col){
        if (row >= 0 && col >= 0){
            if (row < size && col < size){
                return true;
            }
            else{
                return  false; 
            }
        }
        else{
            return false;
        }
    }

    public Stone  Get(int row, int col){
        if((row >= 0 && row < size) && (col >= 0 && col < size)){
            switch (tavola[row][col]) {
                case 1:
                    return Stone.WHITE;
                case 2:
                    return Stone.BLACK;
                case 0:
                    return null;
                default:
                    throw new IllegalStateException("error 404: Stone not found");
            }
        }
        else{
            throw new IndexOutOfBoundsException("è fuori dalla scacchiera");
        }
    }

    public void Set(int row, int col, Stone stone){
        if((row >= 0 && row < size) && (col >= 0 && col < size)){
            if (stone == null){
                tavola[row][col] = 0;
                return;
            }
            switch(stone){
                case WHITE:
                    tavola[row][col] = 1;
                    break;
                case BLACK:
                    tavola[row][col] = 2;
                    break;
                default:
                    tavola[row][col] = 0;
            }
        }
        else{
            throw new IndexOutOfBoundsException("è fuori dalla scacchiera");
        }
    }
    
    private int[][] ToMakeCopy(){
        MakeCopy w = new MakeCopy(tavola);
        int[][] newCopies = w.getCopy();
        return newCopies;
    }

    // i vicini sopra, sotto, sinistra e destra (solo quelli dentro la scacchiera)
    public List<Point> orthogonalNeighbors(int row, int col){
        List<Point> vicini = new ArrayList<>();

        // sopra
        if (InBounds(row - 1, col)){
            vicini.add(new Point(row - 1, col));
        }
        // sotto
        if (InBounds(row + 1, col)){
            vicini.add(new Point(row + 1, col));
        }
        // sinistra
        if (InBounds(row, col - 1)){
            vicini.add(new Point(row, col - 1));
        }
        // destra
        if (InBounds(row, col + 1)){
            vicini.add(new Point(row, col + 1));
        }

        return vicini;
    }

    // i vicini in diagonale (solo quelli dentro la scacchiera)
    public List<Point> diagonalNeighbors(int row, int col){
        List<Point> vicini = new ArrayList<>();

        // in alto a sinistra
        if (InBounds(row - 1, col - 1)){
            vicini.add(new Point(row - 1, col - 1));
        }
        // in alto a destra
        if (InBounds(row - 1, col + 1)){
            vicini.add(new Point(row - 1, col + 1));
        }
        // in basso a sinistra
        if (InBounds(row + 1, col - 1)){
            vicini.add(new Point(row + 1, col - 1));
        }
        // in basso a destra
        if (InBounds(row + 1, col + 1)){
            vicini.add(new Point(row + 1, col + 1));
        }

        return vicini;
    }

    // creo una seconda scacchiera identica, indipendente dall'originale per le varie mosse
    public Board copy(){
        
        Board nuova = new Board(size);
        nuova.tavola = ToMakeCopy();
        return nuova;
    }



}


// Per creare la copia per le modifiche 
class MakeCopy{
    private int[][] clone;

    public MakeCopy(int[][] a){
        setCopier(a);
    }

    private void setCopier(int[][] x){
        this.clone = new int[x.length][];
        for (int i = 0; i < x.length; i++){
            clone[i] = Arrays.copyOf(x[i], x[i].length);
        }
    }
    public int[][] getCopy(){
        return clone;
    }
}

