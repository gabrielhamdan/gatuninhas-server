package org.gatuninhas.api.service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String from;

    public void send(String to, String subject, String template, Map<String, Object> variables) {
        Context context = new Context();
        context.setVariables(variables);
        String html = templateEngine.process("email/" + template, context);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            helper.addInline("logo", new ClassPathResource("logo.png"));
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Falha ao enviar e-mail", e);
        }
    }
//	private final TemplateEngine templateEngine;
//
//	@Value("${GMAIL_CLIENT_ID}")
//	private String clientId;
//
//	@Value("${GMAIL_CLIENT_SECRET}")
//	private String clientSecret;
//
//	@Value("${GMAIL_REFRESH_TOKEN}")
//	private String refreshToken;
//
//	@Value("${GMAIL_SENDER}")
//	private String from;
//
//	private final RestClient restClient = RestClient.create();
//
//	public void send(String to, String subject, String template, Map<String, Object> variables) {
//
//		Context context = new Context();
//		context.setVariables(variables);
//		String html = templateEngine.process("email/" + template, context);
//
//		try {
//			MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
//
//			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
//
//			helper.setFrom(from);
//			helper.setTo(to);
//			helper.setSubject(subject);
//			helper.setText(html, true);
//			helper.addInline("logo", new ClassPathResource("logo.png"));
//
//			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
//			message.writeTo(buffer);
//
//			String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(buffer.toByteArray());
//
//			String accessToken = getAccessToken();
//
//			restClient.post().uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
//					.header("Authorization", "Bearer " + accessToken).contentType(MediaType.APPLICATION_JSON)
//					.body(Map.of("raw", raw)).retrieve().toBodilessEntity();
//
//		} catch (Exception e) {
//			throw new IllegalStateException("Falha ao enviar e-mail", e);
//		}
//	}
//
//	private String getAccessToken() {
//		var form = new LinkedMultiValueMap<String, String>();
//
//		form.add("client_id", clientId);
//		form.add("client_secret", clientSecret);
//		form.add("refresh_token", refreshToken);
//		form.add("grant_type", "refresh_token");
//
//		Map<?, ?> response = restClient.post().uri("https://oauth2.googleapis.com/token")
//				.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(Map.class);
//
//		if (response == null || response.get("access_token") == null) {
//			throw new IllegalStateException("Falha ao obter token do Gmail");
//		}
//
//		return response.get("access_token").toString();
//	}

}
