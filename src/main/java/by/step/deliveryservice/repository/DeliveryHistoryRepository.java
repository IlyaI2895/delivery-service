package by.step.deliveryservice.repository;

import by.step.deliveryservice.entity.DeliveryHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface DeliveryHistoryRepository extends JpaRepository<DeliveryHistory, Long> {

    // Поиск истории по доставке
    List<DeliveryHistory> findByDeliveryIdOrderByChangedAtDesc(Long deliveryId);

    // Поиск изменений по статусу
    List<DeliveryHistory> findByNewStatus(String status);

    // Поиск истории за период
    List<DeliveryHistory> findByChangedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Получить последнее изменение для доставки
    @Query("SELECT dh FROM DeliveryHistory dh WHERE dh.deliveryId = :deliveryId ORDER BY dh.changedAt DESC")
    List<DeliveryHistory> findLastChangeByDeliveryId(@Param("deliveryId") Long deliveryId, Pageable pageable);

    // Подсчет количества изменений статуса
    @Query("SELECT COUNT(dh) FROM DeliveryHistory dh WHERE dh.deliveryId = :deliveryId")
    long countChangesByDeliveryId(@Param("deliveryId") Long deliveryId);
}