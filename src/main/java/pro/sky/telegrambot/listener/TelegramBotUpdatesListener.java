package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.entity.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@EnableScheduling
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    private final TelegramBot telegramBot;
    private final NotificationTaskRepository notificationTaskRepository;

    private static final Pattern PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Autowired
    public TelegramBotUpdatesListener(TelegramBot telegramBot, NotificationTaskRepository notificationTaskRepository) {
        this.telegramBot = telegramBot;
        this.notificationTaskRepository = notificationTaskRepository;
    }

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            if (update.message() != null && update.message().text() != null) {
                Long chatId = update.message().chat().id();
                String messageText = update.message().text().trim();

                if ("/start".equals(messageText)) {
                    SendMessage message = new SendMessage(chatId, "Привет! Отправь мне напоминание в формате:\n\n" + "01.01.2025 12:00 Пора на встречу\n\n" + "Я запомню и напомню вовремя!");
                    telegramBot.execute(message);
                    continue;
                }

                Matcher matcher = PATTERN.matcher(messageText);
                if (matcher.matches()) {
                    String dateTimeStr = matcher.group(1);
                    String text = matcher.group(3).trim();

                    try {
                        LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, FORMATTER);
                        NotificationTask task = new NotificationTask();
                        task.setChatId(chatId);
                        task.setMessage(text);
                        task.setDateTime(dateTime);

                        notificationTaskRepository.save(task);

                        SendMessage message = new SendMessage(chatId, "✅ Напоминание сохранено!\n" + "📅 Дата и время: " + dateTimeStr + "\n" + "📝 Текст: " + text);
                        telegramBot.execute(message);

                    } catch (DateTimeParseException e) {
                        SendMessage message = new SendMessage(chatId, "❌ Не удалось распознать дату. Используй формат:\n\n" + "dd.MM.yyyy HH:mm\n\n" + "Например: 01.01.2025 12:00");
                        telegramBot.execute(message);
                    }
                } else {
                    SendMessage message = new SendMessage(chatId, "⚠️ Формат сообщения не распознан.\n\n" + "Отправь напоминание в формате:\n\n" + "01.01.2025 12:00 Пора на встречу");
                    telegramBot.execute(message);
                }
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}