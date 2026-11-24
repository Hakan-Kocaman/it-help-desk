package com.hakan.webproject.infrastructure.notification;

import com.hakan.webproject.domain.enums.TicketPriorities;
import com.hakan.webproject.domain.models.Ticket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@SpringBootApplication
@EnableAsync
@Service
@Slf4j
public class NotificationService {
    private final RestClient restClient = RestClient.create();

    @Value("${slack.webhook.url}")
    private String webhookUrl;

    @Async
    public void notify(Ticket ticket) {
        String text = """
                %s *Yeni ticket #%s*
                Başlık: %s
                Kategori: %s 
                Öncelik: %s
                """.formatted(
                priorityPrefix(ticket.getPriority()),
                ticket.getNumber(),
                escape(ticket.getTitle()),
                ticket.getCategory(),
                ticket.getPriority());
        Map<String, Object> payload = Map.of(
                "text", text,
                "blocks", List.of(
                        Map.of("type", "divider"),
                        Map.of("type", "section",
                                "text", Map.of("type", "mrkdwn", "text", text)),
                        Map.of("type", "divider")

                )
        );
        send(payload);
    }

    private void send(Map<String, Object> payload) {
        try {
            restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Slack notification error: {}", e.getMessage());
        }
    }
    private String priorityPrefix(TicketPriorities priority) {
        return switch (priority) {
            case Urgent -> ":rotating_light: ";
            case High -> ":warning: ";
            default -> ":white_circle:";
        };
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
