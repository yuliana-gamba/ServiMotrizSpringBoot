package co.edu.sena.servimotriz.dto;

/**
 * Fila genérica de un catálogo (marca, tipo de servicio o medio de pago), solo para mostrar en pantalla
 * (antes: Modelo.ItemCatalogo). "valor" solo se usa en "Tipos de servicio".
 */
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
