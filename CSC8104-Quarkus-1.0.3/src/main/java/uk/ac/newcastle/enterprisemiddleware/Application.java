package uk.ac.newcastle.enterprisemiddleware;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;
import org.h2.tools.Server;

import java.sql.SQLException;

@QuarkusMain
public class Application {

    private static Server server;
    public static void main(String[] args) {
        // Start H2 in server mode to allow remote connections (DBeaver)
        // Skip in test mode as H2DatabaseTestResource handles the database
        String profile = System.getProperty("quarkus.profile");
        if (profile == null || !profile.equals("test")) {
            try {
                server = Server.createTcpServer("-tcpPort", "9092", "-tcpAllowOthers", "-ifNotExists").start();
            } catch (SQLException e) {
                throw new RuntimeException("Could not start H2 server", e);
            }
        }

        // Start the Quarkus app
        Quarkus.run(args);
    }

}
