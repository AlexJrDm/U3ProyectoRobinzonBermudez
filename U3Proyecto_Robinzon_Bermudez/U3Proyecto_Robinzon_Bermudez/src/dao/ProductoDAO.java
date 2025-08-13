/**
 * DAO para operaciones CRUD de productos en MongoDB
 */
package dao;
import modelo.Producto;
import modelo.ListaProductos;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.regex.Pattern;

public class ProductoDAO {
    private final MongoCollection<Document> col;
    
    public ProductoDAO(MongoDatabase db) {
        col = db.getCollection("productos");
    }
    
    // Operaciones CRUD básicas
    public void agregar(Producto p) {
        Document d = new Document("nombre", p.getNombre())
            .append("precio", p.getPrecio())
            .append("cantidad", p.getCantidad())
            .append("categoria", p.getCategoria())
            .append("usuario", p.getUsuario());
        col.insertOne(d);
    }
    
    public void editar(Producto p) {
        col.updateOne(Filters.eq("_id", new ObjectId(p.getId())),
            new Document("$set", new Document("nombre", p.getNombre())
                .append("precio", p.getPrecio())
                .append("cantidad", p.getCantidad())
                .append("categoria", p.getCategoria())));
    }
    
    public void eliminar(String id) {
        col.deleteOne(Filters.eq("_id", new ObjectId(id)));
    }
    
    /**
     * Obtiene todos los productos de un usuario
     */
    public void productosUsuario(String usuario, ListaProductos lista) {
        lista.clear();
        for (Document d : col.find(Filters.eq("usuario", usuario))) {
            lista.add(docAProd(d));
        }
    }
    
    /**
     * Búsqueda avanzada con múltiples filtros
     * @param usuario Usuario propietario
     * @param nombre Filtro por nombre (regex)
     * @param categoria Filtro por categoría exacta
     * @param pMin Precio mínimo
     * @param pMax Precio máximo
     * @param cMin Cantidad mínima
     * @param cMax Cantidad máxima
     * @param lista Lista donde almacenar resultados
     */
    public void buscarAvanzado(String usuario, String nombre, String categoria, 
                              Double pMin, Double pMax, Integer cMin, Integer cMax, 
                              ListaProductos lista) {
        lista.clear();
        org.bson.conversions.Bson filtro = Filters.and(
            Filters.eq("usuario", usuario),
            nombre != null && !nombre.isEmpty() ? 
                Filters.regex("nombre", Pattern.compile(nombre, Pattern.CASE_INSENSITIVE)) : 
                Filters.exists("nombre"),
            categoria != null && !categoria.isEmpty() ? 
                Filters.eq("categoria", categoria) : Filters.exists("categoria"),
            pMin != null ? Filters.gte("precio", pMin) : Filters.exists("precio"),
            pMax != null ? Filters.lte("precio", pMax) : Filters.exists("precio"),
            cMin != null ? Filters.gte("cantidad", cMin) : Filters.exists("cantidad"),
            cMax != null ? Filters.lte("cantidad", cMax) : Filters.exists("cantidad")
        );
        
        for (Document d : col.find(filtro)) {
            lista.add(docAProd(d));
        }
    }
    
    // Convierte Document de MongoDB a objeto Producto
    private Producto docAProd(Document d) {
        return new Producto(d.getObjectId("_id").toString(), d.getString("nombre"),
            d.getDouble("precio"), d.getInteger("cantidad"), 
            d.getString("categoria"), d.getString("usuario"));
    }
}