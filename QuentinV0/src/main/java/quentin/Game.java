package quentin;

import java.util.ArrayList;
import java.util.List;

// la partita: tiene la scacchiera, di chi è il turno, il vincitore e la pie rule
public class Game{
    private Board board;
    private Stone current;          // chi deve muovere adesso
    private Stone winner;           // null finché nessuno ha vinto
    private Point lastMove;         // ultima pietra messa (null all'inizio e dopo un passo)
    private boolean pieDisponibile; // true solo al primo turno del Bianco
    private boolean swapped;        // true se il Bianco ha usato la pie rule
    private int mosseGiocate;       // quante pietre sono state messe dai giocatori

    public Game(int size){
        this.board = new Board(size);
        this.current = Stone.BLACK;     // comincia sempre il Nero
        this.winner = null;
        this.lastMove = null;
        this.pieDisponibile = false;
        this.swapped = false;
        this.mosseGiocate = 0;
    }

    

    public int getSize(){
        return board.getSize();
    }

    // una copia: chi la riceve non può modificare la partita
    public Board getBoard(){
        return board.copy();
    }

    public Stone stoneAt(int row, int col){
        return board.Get(row, col);
    }

    public Stone getCurrent(){
        return current;
    }

    public Stone getWinner(){
        return winner;
    }

    public boolean isOver(){
        return winner != null;
    }

    public Point getLastMove(){
        return lastMove;
    }

    public boolean isSwapped(){
        return swapped;
    }

    // giocatore (0 o 1) controlla il colore:
    // 0 = chi ha aperto col Nero. Dopo la pie rule i colori si scambiano.
    public int playerIndex(Stone colore){
        if (!swapped){
            if (colore == Stone.BLACK){
                return 0;
            }
            return 1;
        }
        else{
            if (colore == Stone.BLACK){
                return 1;
            }
            return 0;
        }
    }


    public MoveResult play(int row, int col){
        
        if (isOver()){
            return MoveResult.GAME_OVER;
        }
        if (!board.InBounds(row, col)){
            return MoveResult.OUT_OF_BOUNDS;
        }
        if (!board.isEmpty(row, col)){
            return MoveResult.OCCUPIED;
        }

        
        Board nuova = Rules.play(board, row, col, current);
        if (nuova == null){
            return MoveResult.ILLEGAL;      // il turno NON passa: il giocatore riprova
        }

        
        board = nuova;
        lastMove = new Point(row, col);
        mosseGiocate++;

        
        pieDisponibile = (mosseGiocate == 1 && current == Stone.BLACK);

        
        winner = WinChecker.winner(board, current);

        
        current = current.opponent();
        return MoveResult.OK;
    }


    public boolean hasLegalMove(){
        if (isOver()){
            return false;
        }
        return Rules.hasLegalMove(board, current);
    }

    public List<Point> legalMoves(){
        if (isOver()){
            return new ArrayList<>();
        }
        return Rules.legalMoves(board, current);
    }

    // si può passare SOLO se non si hanno mosse legali
    public boolean pass(){
        if (isOver() || hasLegalMove()){
            return false;
        }
        lastMove = null;
        pieDisponibile = false;
        current = current.opponent();
        return true;
    }

    // ---------- pie rule ----------

    public boolean canSwap(){
        return !isOver() && pieDisponibile;
    }

    public boolean swapSides(){
        if (!canSwap()){
            return false;
        }
        swapped = true;
        pieDisponibile = false;
        return true;
    }

    
    public MoveResult apply(Move mossa){
        switch (mossa.getType()){
            case PLACE:
                return play(mossa.getRow(), mossa.getCol());
            case PASS:
                if (pass()){
                    return MoveResult.OK;
                }
                return MoveResult.ILLEGAL;
            case SWAP:
                if (swapSides()){
                    return MoveResult.OK;
                }
                return MoveResult.ILLEGAL;
            default:
                throw new IllegalStateException("Tipo di mossa sconosciuto: " + mossa.getType());
        }
    }
}