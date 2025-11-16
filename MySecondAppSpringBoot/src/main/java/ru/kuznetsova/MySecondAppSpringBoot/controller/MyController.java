package ru.kuznetsova.MySecondAppSpringBoot.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.kuznetsova.MySecondAppSpringBoot.model.Request;
import ru.kuznetsova.MySecondAppSpringBoot.model.Response;
import ru.kuznetsova.MySecondAppSpringBoot.service.FeedbackService;

@Slf4j
@RestController
@RequiredArgsConstructor
public class MyController {

    private final FeedbackService feedbackService;

    @PostMapping("/feedback")
    public ResponseEntity<Response> feedback(@Valid @RequestBody Request request,
                                             BindingResult bindingResult) {
        return feedbackService.process(request, bindingResult);
    }

}
