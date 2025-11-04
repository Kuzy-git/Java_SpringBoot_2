package ru.kuznetsova.MySecondAppSpringBoot.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.kuznetsova.MySecondAppSpringBoot.exception.UnsupportedCodeException;
import ru.kuznetsova.MySecondAppSpringBoot.exception.ValidationFailedException;
import ru.kuznetsova.MySecondAppSpringBoot.model.*;
import ru.kuznetsova.MySecondAppSpringBoot.service.ModifyRequestService;
import ru.kuznetsova.MySecondAppSpringBoot.service.ModifyResponseService;
import ru.kuznetsova.MySecondAppSpringBoot.service.ValidationService;
import ru.kuznetsova.MySecondAppSpringBoot.util.DateTimeUtil;

import java.text.SimpleDateFormat;
import java.util.Date;

@Slf4j
@RestController
public class MyController {

    private final ValidationService validationService;
    private final ModifyResponseService modifyResponseService;
    private final ModifyRequestService modifySystemNameRequestService;
    private final ModifyRequestService modifySourceRequestService;

    @Autowired
    public MyController(ValidationService validationService,
                        @Qualifier("ModifySystemTimeResponseService") ModifyResponseService modifyResponseService,
                        @Qualifier("ModifySystemNameRequestService") ModifyRequestService modifySystemNameRequestService,
                        @Qualifier("ModifySourceRequestService") ModifyRequestService modifySourceRequestService) {
        this.validationService = validationService;
        this.modifyResponseService = modifyResponseService;
        this.modifySystemNameRequestService = modifySystemNameRequestService;
        this.modifySourceRequestService = modifySourceRequestService;
    }

    @PostMapping(value = "/feedback")
    public ResponseEntity<Response> feedback(@Valid @RequestBody Request request, BindingResult bindingResult) {

        log.info("Получен request: {}", request);

        try {
            if (bindingResult.hasErrors()) {
                log.error("Ошибки валидации: {}", bindingResult.getAllErrors());
            }
            validationService.isValid(bindingResult);
            log.info("Валидация прошла успешно для uid: {}", request.getUid());

            // Модификация request
            modifySystemNameRequestService.modify(request);
            modifySourceRequestService.modify(request);
            log.info("Модифицированный request отправлен на Service 2: {}", request);

        } catch (Exception e) {
            log.error("Ошибка обработки запроса: {}", e.getMessage(), e);
            Response response = Response.builder()
                    .uid(request.getUid())
                    .operationUid(request.getOperationUid())
                    .systemTime(DateTimeUtil.getCustomFormat().format(new Date()))
                    .code(Codes.FAILED)
                    .errorCode(ErrorCodes.UNKNOWN_EXCEPTION)
                    .errorMessage(ErrorMessage.UNKNOWN)
                    .build();
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        Response modifiedResponse = modifyResponseService.modify(
                Response.builder()
                        .uid(request.getUid())
                        .operationUid(request.getOperationUid())
                        .systemTime(DateTimeUtil.getCustomFormat().format(new Date()))
                        .code(Codes.SUCCESS)
                        .errorCode(ErrorCodes.EMPTY)
                        .errorMessage(ErrorMessage.EMPTY)
                        .build()
        );

        log.info("Response после модификации: {}", modifiedResponse);
        return new ResponseEntity<>(modifiedResponse, HttpStatus.OK);
    }
}
