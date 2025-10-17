import org.example.DAO.TariffPlanDAO;
import org.example.DatabaseConnection;
import org.example.model.TariffPlan;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TariffPlanDAOTest {

    private static final TariffPlanDAO tariffDAO = new TariffPlanDAO();
    private static int testId;

    @BeforeEach
    public void clearTestTariffs() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM tariff_plans WHERE name = 'Тестовий тариф'");
        } catch (Exception e) {
            fail("Не вдалося очистити тестові тарифи: " + e.getMessage());
        }
    }

    @Test
    @Order(1)
    public void testAddTariff() {
        TariffPlan t = new TariffPlan("Тестовий тариф", 123.45, "50 Мбіт/с", "Для тестування");
        tariffDAO.addTariffPlan(t);

        List<TariffPlan> tariffs = tariffDAO.getAllTariffPlans();
        boolean found = tariffs.stream().anyMatch(tp -> tp.getName().equals("Тестовий тариф"));
        assertTrue(found, "Тариф не знайдено після додавання");
    }

    @Test
    @Order(2)
    public void testUpdateTariff() {
        TariffPlan t = new TariffPlan("Тестовий тариф", 123.45, "50 Мбіт/с", "Для тестування");
        tariffDAO.addTariffPlan(t);

        List<TariffPlan> tariffs = tariffDAO.getAllTariffPlans();
        TariffPlan added = tariffs.stream().filter(tp -> tp.getName().equals("Тестовий тариф")).findFirst().orElse(null);

        assertNotNull(added);
        testId = added.getId();

        added.setMonthlyFee(199.99);
        tariffDAO.updateTariffPlan(added);

        TariffPlan updated = tariffDAO.getById(testId);
        assertEquals(199.99, updated.getMonthlyFee());
    }

    @Test
    @Order(3)
    public void testDeleteTariff() {
        TariffPlan t = new TariffPlan("Тестовий тариф", 123.45, "50 Мбіт/с", "Для тестування");
        tariffDAO.addTariffPlan(t);

        TariffPlan added = tariffDAO.getAllTariffPlans().stream()
                .filter(tp -> tp.getName().equals("Тестовий тариф")).findFirst().orElse(null);

        assertNotNull(added);
        tariffDAO.deleteTariffPlan(added.getId());

        TariffPlan deleted = tariffDAO.getById(added.getId());
        assertNull(deleted);
    }
}
