package ru.kuznetsova.MySecondAppSpringBoot.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ru.kuznetsova.MySecondAppSpringBoot.model.Request;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service("ModifySystemNameRequestService")
public class ModifySystemNameRequestService implements ModifyRequestService {

    @Override
    public void modify(Request request) {
        request.setSystemName("Service 1");
        request.setSystemTime(Instant.now().toString()); // текущее время ISO

        // Отправка на Service 2
        HttpEntity<Request> entity = new HttpEntity<>(request);
        new RestTemplate().exchange(
                "http://localhost:8084/feedback",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<>() {}
        );
    }
}

