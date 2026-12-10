package quentin;

//costruisce una scacchiera da un "disegno"
// B = pietra nera, W = pietra bianca, . = vuoto
public class Posizioni{

    public static Board crea(String... righe){
        Board board = new Board(righe.length);
        for (int r = 0; r < righe.length; r++){
            for (int c = 0; c < righe.length; c++){
                char carattere = righe[r].charAt(c);
                if (carattere == 'B'){
                    board.Set(r, c, Stone.BLACK);
                }
                else if (carattere == 'W'){
                    board.Set(r, c, Stone.WHITE);
                }
            }
        }
        return board;
    }
}
