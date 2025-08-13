/**
 * Singleton para conexión a MongoDB
 * Maneja conexión única a la base de datos
 */
package db;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDBConnection {
    private static MongoDBConnection instancia;
    private MongoClient cliente;
    private MongoDatabase db;
    
    private MongoDBConnection() {
        try {
            cliente = MongoClients.create("mongodb://localhost:27017");
            db = cliente.getDatabase("inventarioapp");
        } catch (Exception e) {
            System.err.println("Error al conectar a MongoDB: " + e.getMessage());
            db = null;
        }
    }
    
    /**
     * Obtiene instancia única de la conexión (Singleton)
     */
    public static synchronized MongoDBConnection get() {
        if (instancia == null) instancia = new MongoDBConnection();
        return instancia;
    }
    
    public MongoDatabase db() {
        return db;
    }
}