package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import java.util.Map;
import java.util.Locale;

public interface MailService {

    void sendText(String to, String subject, String text);

    void sendHtml(String to, String subject, String html);

    void sendTemplate(String to,
                      String subjectKey,
                      String templateName,
                      Map<String, Object> variables,
                      Locale locale);

}