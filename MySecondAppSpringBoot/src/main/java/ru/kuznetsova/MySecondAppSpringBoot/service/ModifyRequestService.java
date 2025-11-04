package ru.kuznetsova.MySecondAppSpringBoot.service;

import org.springframework.stereotype.Service;
import ru.kuznetsova.MySecondAppSpringBoot.model.Request;

@Service
public interface ModifyRequestService {

    void modify(Request request);
}
