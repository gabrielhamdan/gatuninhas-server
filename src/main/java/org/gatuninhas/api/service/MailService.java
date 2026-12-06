package org.gatuninhas.api.service;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public interface MailService {

	void send(String to, String subject, String template, Map<String, Object> variables);

}
