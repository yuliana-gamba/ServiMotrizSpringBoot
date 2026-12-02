package co.edu.sena.servimotriz.dto;


public class ItemCatalogo {

    private int id;
    private String nombre;
    private double valor;

    public ItemCatalogo(int id, String nombre, double valor) {
        this.id = id;
        this.nombre = nombre;
        this.valor = valor;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getValor() {
        return valor;
    }

}
