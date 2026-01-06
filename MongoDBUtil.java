import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

/**
 * Utility class to manage MongoDB connection
 * Provides easy access to the database and collection
 */
public class MongoDBUtil {
    
    // MongoDB connection details
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "investment_planner";
    private static final String COLLECTION_NAME = "goals";
    
    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static MongoCollection<Document> goalsCollection;
    
    /**
     * Initialize MongoDB connection
     * Call this method once at application startup
     */
    public static void connect() {
        try {
            // Create connection settings
            ConnectionString connString = new ConnectionString(CONNECTION_STRING);
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(connString)
                    .build();
            
            // Create MongoDB client
            mongoClient = MongoClients.create(settings);
            
            // Get database reference
            database = mongoClient.getDatabase(DATABASE_NAME);
            
            // Get collection reference
            goalsCollection = database.getCollection(COLLECTION_NAME);
            
            System.out.println("✓ Connected to MongoDB successfully!");
            
        } catch (Exception e) {
            System.err.println("✗ Failed to connect to MongoDB: " + e.getMessage());
            System.err.println("Make sure MongoDB is running on localhost:27017");
        }
    }
    
    /**
     * Get the goals collection
     * @return MongoCollection for goals
     */
    public static MongoCollection<Document> getGoalsCollection() {
        if (goalsCollection == null) {
            connect();
        }
        return goalsCollection;
    }
    
    /**
     * Close MongoDB connection
     * Call this method when application exits
     */
    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("✓ MongoDB connection closed");
        }
    }
}
