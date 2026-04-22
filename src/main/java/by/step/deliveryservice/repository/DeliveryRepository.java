package by.step.deliveryservice.repository;

import by.step.deliveryservice.entity.Delivery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    // Базовые методы поиска
    Optional<Delivery> findByOrderId(Long orderId);
    List<Delivery> findByDriverId(Long driverId);
    List<Delivery> findByStatus(String status);
    long countByDriverId(Long driverId);
    long countByDriverIdAndStatusIn(Long driverId, List<String> statuses);

    // Поиск с пагинацией
    Page<Delivery> findByDriverId(Long driverId, Pageable pageable);
    Page<Delivery> findByStatus(String status, Pageable pageable);

    // Поиск по диапазону дат
    List<Delivery> findByStartedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<Delivery> findByCompletedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Поиск активных доставок
    @Query("SELECT d FROM Delivery d WHERE d.status IN ('assigned', 'in_transit')")
    List<Delivery> findActiveDeliveries();

    // Поиск доставок водителя по статусу
    List<Delivery> findByDriverIdAndStatus(Long driverId, String status);

    // Поиск доставок с деталями водителя
    @Query("SELECT d FROM Delivery d LEFT JOIN FETCH d.driver WHERE d.id = :id")
    Optional<Delivery> findByIdWithDriver(@Param("id") Long id);

    @Query("SELECT d FROM Delivery d LEFT JOIN FETCH d.driver WHERE d.orderId = :orderId")
    Optional<Delivery> findByOrderIdWithDriver(@Param("orderId") Long orderId);

    // Статистика по доставкам
    @Query("SELECT COUNT(d) FROM Delivery d WHERE d.status = :status")
    long countByStatus(@Param("status") String status);

    @Query(value = "SELECT status, COUNT(*), AVG(EXTRACT(EPOCH FROM (completed_at - started_at))/3600.0) as avg_hours " +
            "FROM deliveries WHERE completed_at IS NOT NULL AND started_at IS NOT NULL GROUP BY status", nativeQuery = true)
    List<Object[]> getDeliveryStatsByStatus();

    // Получить среднее время доставки
    @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (completed_at - started_at))/3600.0) FROM deliveries " +
            "WHERE status = 'delivered' AND started_at IS NOT NULL AND completed_at IS NOT NULL", nativeQuery = true)
    Double getAverageDeliveryTimeHours();

    // Получить доставки за последние N дней
    @Query("SELECT d FROM Delivery d WHERE d.createdAt >= :date")
    List<Delivery> findDeliveriesFromLastDays(@Param("date") LocalDateTime date);

    // Обновление статуса доставки
    @Modifying
    @Query("UPDATE Delivery d SET d.status = :status, d.updatedAt = CURRENT_TIMESTAMP WHERE d.id = :id")
    int updateDeliveryStatus(@Param("id") Long id, @Param("status") String status);

    // Завершить доставку
    @Modifying
    @Query("UPDATE Delivery d SET d.status = 'delivered', d.completedAt = CURRENT_TIMESTAMP, d.updatedAt = CURRENT_TIMESTAMP " +
            "WHERE d.id = :id AND d.status IN ('assigned', 'in_transit')")
    int completeDelivery(@Param("id") Long id);

    // Начать доставку
    @Modifying
    @Query("UPDATE Delivery d SET d.status = 'in_transit', d.startedAt = CURRENT_TIMESTAMP, d.updatedAt = CURRENT_TIMESTAMP " +
            "WHERE d.id = :id AND d.status = 'assigned'")
    int startDelivery(@Param("id") Long id);

    // Получить количество доставок по водителям
    @Query("SELECT d.driverId, COUNT(d) FROM Delivery d GROUP BY d.driverId ORDER BY COUNT(d) DESC")
    List<Object[]> countDeliveriesByDriver();

    // Проверить, есть ли активная доставка у заказа
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Delivery d " +
            "WHERE d.orderId = :orderId AND d.status IN ('assigned', 'in_transit')")
    boolean hasActiveDeliveryForOrder(@Param("orderId") Long orderId);
}