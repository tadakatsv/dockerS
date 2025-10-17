import org.example.DAO.ClientDAO;
import org.example.model.Client;
import org.example.DatabaseConnection;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ClientDAOTest {

    private static final ClientDAO clientDAO = new ClientDAO();
    private static int testClientId;

    @BeforeEach
    public void clearTestClientIfExists() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM clients WHERE contact_info = 'test@example.com'");
        } catch (Exception e) {
            fail("Failed to clean test data: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddClient() {
        Client client = new Client("Тест Клієнт", "вул. Тестова 123", "test@example.com");
        clientDAO.addClient(client);

        List<Client> clients = clientDAO.getAllClients();
        boolean found = clients.stream().anyMatch(c -> c.getContactInfo().equals("test@example.com"));
        assertTrue(found, "Клієнта не знайдено після додавання");
    }

    @Test
    @Order(2)
    public void testUpdateClient() {
        Client client = new Client("Тест Клієнт", "вул. Тестова 123", "test@example.com");
        clientDAO.addClient(client);

        List<Client> clients = clientDAO.getAllClients();
        Client added = clients.stream()
                .filter(c -> c.getContactInfo().equals("test@example.com"))
                .findFirst().orElse(null);

        assertNotNull(added);
        testClientId = added.getId();

        added.setName("Оновлений Тест");
        clientDAO.updateClient(added);

        Client updated = clientDAO.getById(testClientId);
        assertEquals("Оновлений Тест", updated.getName());
    }

    @Test
    @Order(3)
    public void testDeleteClient() {
        Client client = new Client("Тест Клієнт", "вул. Тестова 123", "test@example.com");
        clientDAO.addClient(client);

        List<Client> clients = clientDAO.getAllClients();
        Client added = clients.stream()
                .filter(c -> c.getContactInfo().equals("test@example.com"))
                .findFirst().orElse(null);

        assertNotNull(added);
        clientDAO.deleteClient(added.getId());

        Client deleted = clientDAO.getById(added.getId());
        assertNull(deleted);
    }
}
