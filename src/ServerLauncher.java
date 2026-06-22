import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerLauncher {
    public static void main(String[] args) {
        try {
            // Start the standard RMI registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            
            VLSService service = new VLSServiceImpl();
            registry.rebind("VLSService", service);
            
            System.out.println("VLS Distributed Service Backend Server is running...");
        } catch (Exception e) {
            System.err.println("Server execution failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
