import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VLSServiceImpl extends UnicastRemoteObject implements VLSService {

    public VLSServiceImpl() throws RemoteException {
        super();
        // Initialize the database tables on startup
        DatabaseHandler.setupDatabase();
    }

    @Override
    public List<String> loadGenres() throws RemoteException {
        List<String> genres = new ArrayList<>();
        String sql = "SELECT genre FROM Genres WHERE isactive = 1 ORDER BY genre";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                genres.add(rs.getString("genre"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return genres;
    }

    @Override
    public void saveGenre(String genreName) throws RemoteException {
        String sql = "INSERT INTO Genres (genre, isactive) VALUES (?, 1)";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, genreName);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void removeGenre(String genreName) throws RemoteException {
        String sql = "UPDATE Genres SET isactive = 0 WHERE genre = ?";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, genreName);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<String> loadRegisteredCustomers() throws RemoteException {
        List<String> customers = new ArrayList<>();
        String sql = "SELECT Fullname FROM Clients WHERE isactive = 1 ORDER BY Fullname";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                customers.add(rs.getString("Fullname"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    @Override
    public void saveCustomer(String name, String phone, String email) throws RemoteException {
        String sql = "INSERT INTO Clients (Fullname, Phone, Email, isactive) VALUES (?, ?, ?, 1)";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.setString(3, email);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void removeCustomer(String name) throws RemoteException {
        String sql = "UPDATE Clients SET isactive = 0 WHERE Fullname = ?";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<String> loadRegisteredMovies() throws RemoteException {
        List<String> movies = new ArrayList<>();
        String sql = "SELECT Title FROM Movies WHERE isactive = 1 ORDER BY Title";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                movies.add(rs.getString("Title"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }

    @Override
    public void saveMovie(String title, String genreName) throws RemoteException {
        String genreSql = "SELECT id FROM Genres WHERE genre = ? AND isactive = 1";
        String insertSql = "INSERT INTO Movies (Title, genre_id, isactive) VALUES (?, ?, 1)";
        try (Connection conn = DatabaseHandler.connect()) {
            int genreId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(genreSql)) {
                pstmt.setString(1, genreName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) genreId = rs.getInt("id");
                }
            }
            if (genreId != -1) {
                try (PreparedStatement pstmt2 = conn.prepareStatement(insertSql)) {
                    pstmt2.setString(1, title);
                    pstmt2.setInt(2, genreId);
                    pstmt2.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void removeMovie(String title) throws RemoteException {
        String sql = "DELETE FROM Movies WHERE Title = ?";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Map<String, Integer> loadCustomersMap() throws RemoteException {
        Map<String, Integer> customerMap = new HashMap<>();
        String sql = "SELECT id, Fullname FROM Clients WHERE isactive = 1 ORDER BY Fullname";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                customerMap.put(rs.getString("Fullname"), rs.getInt("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customerMap;
    }

    @Override
    public List<String> loadMoviesForGenre(String genreName, Map<String, Integer> movieIdsOut) throws RemoteException {
        List<String> movies = new ArrayList<>();
        String sql = "SELECT m.id, m.Title FROM Movies m JOIN Genres g ON m.genre_id = g.id " +
                     "WHERE g.genre = ? AND m.isactive = 1 ORDER BY m.Title";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, genreName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String title = rs.getString("Title");
                    movies.add(title);
                    movieIdsOut.put(title, rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }

    @Override
    public List<String> loadBorrowedRentals(String customerName, Map<String, Integer> rentalIdsOut) throws RemoteException {
        List<String> borrowed = new ArrayList<>();
        String sql = "SELECT r.id AS rental_id, m.Title FROM Rentals r " +
                     "JOIN Movies m ON r.movie_id = m.id " +
                     "JOIN Clients c ON r.client_id = c.id " +
                     "WHERE c.Fullname = ? AND r.isreturned = 0";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String title = rs.getString("Title");
                    borrowed.add(title);
                    rentalIdsOut.put(title, rs.getInt("rental_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return borrowed;
    }

    @Override
    public List<String> loadReturnedRentals() throws RemoteException {
        List<String> returned = new ArrayList<>();
        String sql = "SELECT m.Title FROM Rentals r JOIN Movies m ON r.movie_id = m.id WHERE r.isreturned = 1";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                returned.add(rs.getString("Title"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return returned;
    }

    @Override
    public void saveRental(int clientId, int movieId) throws RemoteException {
        String sql = "INSERT INTO Rentals (client_id, movie_id, rental_date, isreturned) VALUES (?, ?, ?, 0)";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, clientId);
            pstmt.setInt(2, movieId);
            pstmt.setDate(3, Date.valueOf(LocalDate.now()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void returnMovie(int rentalId) throws RemoteException {
        String sql = "UPDATE Rentals SET isreturned = 1, return_date = ? WHERE id = ?";
        try (Connection conn = DatabaseHandler.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(LocalDate.now()));
            pstmt.setInt(2, rentalId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
