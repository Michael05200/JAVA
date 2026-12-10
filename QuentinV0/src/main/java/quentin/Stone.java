package quentin;

// creiamo la Classe per il colore delle "pietre"
public enum Stone{
    WHITE, BLACK;

    public Stone opponent(){
        switch(this){
            case WHITE:
                return Stone.BLACK;
            
            case BLACK:
                return Stone.WHITE;
            
            default:
                throw new IllegalStateException("Colore sconosciuto: " + this);
        }
    }
}

// metto this perchè deve verificare "se stesso"