package by.step.deliveryservice.repository;

import by.step.deliveryservice.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    // Базовые методы поиска
    List<Driver> findByStatus(String status);
    Optional<Driver> findByPhone(String phone);
    Optional<Driver> findByEmail(String email);
    Optional<Driver> findByLicenseNumber(String licenseNumber);

    // Поиск по имени
    List<Driver> findByFirstNameContainingIgnoreCase(String firstName);
    List<Driver> findByLastNameContainingIgnoreCase(String lastName);

    // Поиск свободных водителей
    List<Driver> findByStatusOrderByHireDateAsc(String status);

    // Поиск водителей, нанятых после определенной даты
    List<Driver> findByHireDateAfter(LocalDate date);

    // Проверка существования
    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);
    boolean existsByLicenseNumber(String licenseNumber);

    // Получить всех водителей с сортировкой
    List<Driver> findAllByOrderByHireDateDesc();
    List<Driver> findAllByOrderByStatusAsc();

    // Статистика по статусам
    @Query("SELECT d.status, COUNT(d) FROM Driver d GROUP BY d.status")
    List<Object[]> getDriverStatsByStatus();

    // Получить водителей с количеством доставок
    @Query("SELECT d, COUNT(del) as deliveryCount FROM Driver d " +
            "LEFT JOIN Delivery del ON d.id = del.driverId " +
            "GROUP BY d.id ORDER BY deliveryCount DESC")
    List<Object[]> findDriversWithDeliveryCount();

    // Получить водителей без доставок
    @Query("SELECT d FROM Driver d WHERE d.id NOT IN (SELECT DISTINCT del.driverId FROM Delivery del)")
    List<Driver> findDriversWithoutDeliveries();

    // Обновление статуса водителя
    @Modifying
    @Query("UPDATE Driver d SET d.status = :status, d.updatedAt = CURRENT_TIMESTAMP WHERE d.id = :driverId")
    int updateDriverStatus(@Param("driverId") Long driverId, @Param("status") String status);

    // Подсчет водителей по статусу
    long countByStatus(String status);
}