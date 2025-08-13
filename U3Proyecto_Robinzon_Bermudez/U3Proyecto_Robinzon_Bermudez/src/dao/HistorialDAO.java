/**
 * DAO para gestión de historial de operaciones en MongoDB
 */
package dao;
import modelo.OperacionHistorial;
import modelo.ListaHistorial;
import modelo.Producto;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import java.util.Date;

public class HistorialDAO {
    private final MongoCollection<Document> col;
    
    public HistorialDAO(MongoDatabase db) {
        col = db.getCollection("historial");
    }
    
    /**
     * Registra operación en el historial
     * @param usuario Usuario que realiza la operación
     * @param operacion Tipo de operación (ALTA, BAJA, MODIFICACION)
     * @param p Producto involucrado
     */
    public void registrar(String usuario, String operacion, Producto p) {
        Document d = new Document("usuario", usuario)
            .append("operacion", operacion)
            .append("nombre", p.getNombre())
            .append("categoria", p.getCategoria())
            .append("cantidad", p.getCantidad())
            .append("precio", p.getPrecio())
            .append("fecha", new Date());
        col.insertOne(d);
    }
    
    /**
     * Obtiene historial completo de un usuario ordenado por fecha
     */
    public void historialUsuario(String usuario, ListaHistorial lista) {
        lista.clear();
        for (Document d : col.find(Filters.eq("usuario", usuario)).sort(new Document("fecha", -1))) {
            lista.add(new OperacionHistorial(
                d.getString("usuario"),
                d.getString("operacion"),
                d.getString("nombre"),
                d.getString("categoria"),
                d.getInteger("cantidad"),
                d.getDouble("precio"),
                d.getDate("fecha")
            ));
        }
    }
}
