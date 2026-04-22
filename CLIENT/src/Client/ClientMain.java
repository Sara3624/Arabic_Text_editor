package Client;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import Common.IBLLFacade;



public class ClientMain {
	    public static void main(String[] args) {
	        try {
	            // Connect to the RMI registry running on localhost at port 1093
	            Registry registry = LocateRegistry.getRegistry("localhost", 1093);

	            // Lookup the remote service "Server"
	            IBLLFacade service = (IBLLFacade) registry.lookup("Server");

	            // Example: Call a method on the remote object to verify the connection
	            System.out.println("Connected to RMI Server.");

	            // Example method call - You can replace this with actual functionality
	            String result = service.transliterateAndStore("Sample content");
	            System.out.println("Result from transliteration: " + result);

	            // Launch the Presentation Layer
	            new Presentation(service);

	        } catch (Exception e) {
	            System.err.println("Client exception: " + e.getMessage());
	            e.printStackTrace();
	        }
	    }
}
