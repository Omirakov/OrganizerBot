package pro.sky.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pro.sky.telegrambot.entity.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {

    List<NotificationTask> findByDateTimeBefore(LocalDateTime dateTime);

    List<NotificationTask> findByDateTimeBetween(LocalDateTime startOfMinute, LocalDateTime endOfMinute);

    List<NotificationTask> findByChatId(Long chatId);

    List<NotificationTask> findByChatIdAndDateTimeBefore(Long chatId, LocalDateTime dateTime);
}