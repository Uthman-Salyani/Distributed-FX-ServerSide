import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public interface VLSService extends Remote {
    // Genres Methods
    List<String> loadGenres() throws RemoteException;
    void saveGenre(String genreName) throws RemoteException;
    void removeGenre(String genreName) throws RemoteException;

    // Customers Methods
    List<String> loadRegisteredCustomers() throws RemoteException;
    void saveCustomer(String name, String phone, String email) throws RemoteException;
    void removeCustomer(String name) throws RemoteException;

    // Movies Methods
    List<String> loadRegisteredMovies() throws RemoteException;
    void saveMovie(String title, String genreName) throws RemoteException;
    void removeMovie(String title) throws RemoteException;

    // Rentals Methods
    Map<String, Integer> loadCustomersMap() throws RemoteException;
    List<String> loadMoviesForGenre(String genreName, Map<String, Integer> movieIdsOut) throws RemoteException;
    List<String> loadBorrowedRentals(String customerName, Map<String, Integer> rentalIdsOut) throws RemoteException;
    List<String> loadReturnedRentals() throws RemoteException;
    void saveRental(int clientId, int movieId) throws RemoteException;
    void returnMovie(int rentalId) throws RemoteException;
}