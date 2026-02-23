package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationTaskService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTaskService.class);

    private final NotificationTaskRepository repository;
    private final TelegramBot telegramBot;

    public NotificationTaskService(NotificationTaskRepository repository, TelegramBot telegramBot) {
        this.repository = repository;
        this.telegramBot = telegramBot;
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void sendNotifications() {
        try {
            LocalDateTime now = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
            logger.info("Проверка напоминаний для времени: {}", now);

            List<NotificationTask> tasks = repository.findByDateTimeBefore(now);

            for (NotificationTask task : tasks) {
                SendMessage message = new SendMessage(task.getChatId(), task.getMessage());
                SendResponse response = telegramBot.execute(message);

                if (response.isOk()) {
                    logger.info("✅ Напоминание отправлено: {} | Текст: '{}'", task.getChatId(), task.getMessage());
                } else {
                    logger.error("❌ Ошибка отправки напоминания: {} | Код: {} | Описание: {}", task.getChatId(), response.errorCode(), response.description());
                }
            }

            if (!tasks.isEmpty()) {
                repository.deleteAll(tasks);
                logger.info("🗑 Удалено {} напоминаний из БД", tasks.size());
            }

        } catch (Exception e) {
            logger.error("🚨 Ошибка при выполнении рассылки напоминаний", e);
        }
    }
}