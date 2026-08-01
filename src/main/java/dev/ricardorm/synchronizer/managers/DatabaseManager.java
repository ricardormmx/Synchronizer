package dev.ricardorm.synchronizer.managers;

import com.google.gson.Gson;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import dev.ricardorm.synchronizer.Synchronizer;
import dev.ricardorm.synchronizer.objects.PlayerData;
import org.bson.UuidRepresentation;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;

public class DatabaseManager {

    private final Synchronizer plugin;
    private MongoClient mongoClient;
    private MongoDatabase mongoDatabase;
    private MongoCollection<PlayerData> mongoCollection;

    public DatabaseManager(Synchronizer plugin) {
        this.plugin = plugin;
        setupConnections();
    }

    private void setupConnections() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            setupMongoClientConnection();
        });
    }

    public void closeConnections() {
        if (mongoClient != null)
            mongoClient.close();
    }

    private void setupMongoClientConnection() {
        FileConfiguration config = plugin.getConfig();
        String path = "databases.mongodb";
        String host = config.getString(path + ".host");
        int port = config.getInt(path + ".port");
        String database = config.getString(path + ".database");
        String collection = config.getString(path + ".collection");
        String username = config.getString(path + ".username");
        String password = config.getString(path + ".password");

        String uri;
        if (username != null && !username.isEmpty() && password != null && !password.isEmpty()) {
            uri = "mongodb://" + username + ":" + password + "@" + host + ":" + port;
        } else {
            uri = "mongodb://" + host + ":" + port;
        }
        CodecRegistry pojoCodecRegistry = CodecRegistries.fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                CodecRegistries.fromProviders(PojoCodecProvider.builder()
                        .automatic(true)
                        .build())
        );
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .codecRegistry(pojoCodecRegistry)
                .build();
        mongoClient = MongoClients.create(settings);
        setupMongoDatabase(database, collection);
    }

    private void setupMongoDatabase(String database, String collection) {
        if (database == null || database.isEmpty()) {
            plugin.getLogger().warning("MongoDB database name is not set in the configuration.");
            return;
        }
        try {
            mongoDatabase = mongoClient.getDatabase(database);
            setupMongoCollection(collection);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("An error occurred while trying to connect to the MongoDB database: " + e.getMessage());
        }
    }

    private void setupMongoCollection(String collection) {
        if (collection == null || collection.isEmpty()) {
            plugin.getLogger().warning("MongoDB collection name is not set in the configuration.");
            return;
        }
        try {
            mongoCollection = mongoDatabase.getCollection(collection, PlayerData.class);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("An error occurred while trying to connect to the MongoDB collection: " + e.getMessage());
        }
    }

    public MongoClient getMongoClient() {
        return mongoClient;
    }

    public MongoDatabase getMongoDatabase() {
        return mongoDatabase;
    }

    public MongoCollection<PlayerData> getMongoCollection() {
        return mongoCollection;
    }

}
