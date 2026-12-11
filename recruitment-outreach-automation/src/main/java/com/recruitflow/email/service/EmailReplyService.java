package com.recruitflow.email.service;

import com.recruitflow.email.entity.EmailDraft;
import jakarta.mail.*;
import jakarta.mail.search.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.Properties;

@Service
public class EmailReplyService {

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    public boolean hasRecruiterReplied(EmailDraft draft) {

        Properties properties = new Properties();
        properties.put("mail.store.protocol", "imaps");
        properties.put("mail.imaps.host", "imap.gmail.com");
        properties.put("mail.imaps.port", "993");
        properties.put("mail.imaps.ssl.enable", "true");

        try {
            Session session = Session.getInstance(properties);

            Store store = session.getStore("imaps");
            store.connect("imap.gmail.com", username, password);

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            SearchTerm searchTerm = new AndTerm(
                    new FromStringTerm(draft.getRecruiterEmail()),
                    new ReceivedDateTerm(
                            ComparisonTerm.GT,
                            Date.from(draft.getSentAt()
                                    .atZone(ZoneId.systemDefault())
                                    .toInstant())
                    )
            );

            Message[] messages = inbox.search(searchTerm);

            inbox.close(false);
            store.close();

            return messages.length > 0;

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not check recruiter replies.", e);
        }
    }
}