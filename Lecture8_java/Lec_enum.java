public class Lec_enum{
    public static void main(String[] args){
        Enviroment nether = new Enviroment(RoleObject.UNKNOW, 1, "Netherite");
        System.out.println(nether.getName());
        System.out.println(nether.getObject());

    }
}


class Enviroment{
    private int id_object;
    private String name_object;
    private RoleObject Role_object;

    public Enviroment(RoleObject a, int x, String name){
        setObject(a);
        setID(x);
        setName(name);
    }

    private void setObject(RoleObject z){
        this.Role_object = z;
    }

    public RoleObject getObject(){
        return Role_object;
    }

    private void setID(int b){
        this.id_object = b;
    }

    public int getID(){
        return id_object;
    }

    private void setName(String n){
        this.name_object = n;
    }

    public String getName(){
        return name_object;
    }


}


enum RoleObject{
    ATTACK, DEFENSE, UNKNOW;
}