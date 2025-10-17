import org.example.DAO.ClientDAO;
import org.example.DAO.ContractDAO;
import org.example.DAO.TariffPlanDAO;
import org.example.model.Contract;
import org.example.DatabaseConnection;
import org.example.model.Client;
import org.example.model.TariffPlan;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ContractDAOTest {

    private static final ContractDAO dao = new ContractDAO();
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final TariffPlanDAO tariffDAO = new TariffPlanDAO();

    private static int testContractId;
    private static int clientId;
    private static int tariffId;

    @BeforeAll
    public static void setupDependencies() {
        // Створюємо тестового клієнта
        clientDAO.addClient(new Client("Контракт Тест", "вул. Контрактова", "contract@example.com"));
        clientId = clientDAO.getAllClients().stream()
                .filter(c -> c.getContactInfo().equals("contract@example.com"))
                .findFirst().get().getId();

        // Створюємо тестовий тариф
        tariffDAO.addTariffPlan(new TariffPlan("Тариф Контракт", 111.0, "10 Мбіт/с", "Тестовий тариф"));
        tariffId = tariffDAO.getAllTariffPlans().stream()
                .filter(t -> t.getName().equals("Тариф Контракт"))
                .findFirst().get().getId();
    }

    @AfterAll
    public static void cleanDependencies() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM contracts WHERE client_id = " + clientId);
            stmt.executeUpdate("DELETE FROM clients WHERE id = " + clientId);
            stmt.executeUpdate("DELETE FROM tariff_plans WHERE id = " + tariffId);
        } catch (Exception e) {
            fail("Не вдалося видалити залежності після тестів: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddContract() {
        Contract c = new Contract(clientId, tariffId, LocalDate.of(2030, 1, 1), true);
        dao.addContract(c);

        List<Contract> all = dao.getAllContracts();
        Contract found = all.stream()
                .filter(ct -> ct.getClientId() == clientId && ct.getTariffId() == tariffId)
                .findFirst().orElse(null);

        assertNotNull(found);
        testContractId = found.getId();
    }

    @Test
    @Order(2)
    public void testUpdateContract() {
        Contract c = dao.getById(testContractId);
        assertNotNull(c);

        c.setActive(false);
        dao.updateContract(c);

        Contract updated = dao.getById(testContractId);
        assertFalse(updated.isActive());
    }

    @Test
    @Order(3)
    public void testDeleteContract() {
        dao.deleteContract(testContractId);
        Contract deleted = dao.getById(testContractId);
        assertNull(deleted);
    }
}
