import com.sun.net.httpserver.HttpServer;
import handler.BillHandler;
import handler.CategoryHandler;
import handler.ItemHandler;
import handler.StaticHandler;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/items", new ItemHandler());
        server.createContext("/api/categories", new CategoryHandler());
        server.createContext("/api/bills", new BillHandler());
        server.createContext("/", new StaticHandler("web"));
        server.setExecutor(null);
        server.start();
        System.out.println("Server running at http://localhost:8080");
    }
}
