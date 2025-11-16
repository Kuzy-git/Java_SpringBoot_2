package ru.kuznetsova.MySecondAppSpringBoot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import ru.kuznetsova.MySecondAppSpringBoot.model.*;
import ru.kuznetsova.MySecondAppSpringBoot.util.DateTimeUtil;

import java.util.Date;

@Slf4j
@Service
public class FeedbackService {

    private final ValidationService validationService;
    private final ModifyResponseService modifyResponseService;
    private final ModifyRequestService modifySystemNameRequestService;
    private final ModifyRequestService modifySourceRequestService;
    private final AnnualBonusService annualBonusService;

    @Autowired
    public FeedbackService(ValidationService validationService,
                           @Qualifier("ModifySystemTimeResponseService") ModifyResponseService modifyResponseService,
                           @Qualifier("ModifySystemNameRequestService") ModifyRequestService modifySystemNameRequestService,
                           @Qualifier("ModifySourceRequestService") ModifyRequestService modifySourceRequestService,
                           AnnualBonusService annualBonusService) {
        this.validationService = validationService;
        this.modifyResponseService = modifyResponseService;
        this.modifySystemNameRequestService = modifySystemNameRequestService;
        this.modifySourceRequestService = modifySourceRequestService;
        this.annualBonusService = annualBonusService;
    }

    public ResponseEntity<Response> process(Request request, BindingResult bindingResult) {

        log.info("Получен request: {}", request);

        double annualBonus = 0;
        double quarterlyBonus = 0;

        try {
            // Проверка валидации
            if (bindingResult.hasErrors()) {
                log.error("Ошибки валидации: {}", bindingResult.getAllErrors());
            }
            validationService.isValid(bindingResult);
            log.info("Валидация прошла успешно для uid: {}", request.getUid());

            // Модификация request
            modifySystemNameRequestService.modify(request);
            modifySourceRequestService.modify(request);
            log.info("Модифицированный request отправлен на Service 2: {}", request);

            // Получаем enum позиции
            Positions positionEnum = Positions.valueOf(request.getPosition().toUpperCase());

            // Расчёт годового бонуса
            annualBonus = annualBonusService.calculate(
                    positionEnum,
                    request.getSalary(),
                    request.getBonus(),
                    request.getWorkDays()
            );

            // Расчёт квартального бонуса для менеджеров
            if (positionEnum.isManager()) {
                quarterlyBonus = annualBonusService.calculateQuarterBonus(
                        positionEnum,
                        request.getSalary(),
                        request.getBonus()
                );
            }

            log.info("Годовой бонус: {}, Квартальный бонус: {}", annualBonus, quarterlyBonus);

        } catch (Exception e) {
            log.error("Ошибка обработки запроса: {}", e.getMessage(), e);

            Response response = Response.builder()
                    .uid(request.getUid())
                    .operationUid(request.getOperationUid())
                    .systemTime(DateTimeUtil.getCustomFormat().format(new Date()))
                    .code(Codes.FAILED)
                    .errorCode(ErrorCodes.UNKNOWN_EXCEPTION)
                    .errorMessage(ErrorMessage.UNKNOWN)
                    .annualBonus(annualBonus)
                    .annualBonus(quarterlyBonus)
                    .build();

            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // Формирование успешного ответа
        Response modifiedResponse = modifyResponseService.modify(
                Response.builder()
                        .uid(request.getUid())
                        .operationUid(request.getOperationUid())
                        .systemTime(DateTimeUtil.getCustomFormat().format(new Date()))
                        .code(Codes.SUCCESS)
                        .errorCode(ErrorCodes.EMPTY)
                        .errorMessage(ErrorMessage.EMPTY)
                        .annualBonus(annualBonus)
                        .annualBonus(quarterlyBonus)
                        .build()
        );

        log.info("Response после модификации: {}", modifiedResponse);

        return new ResponseEntity<>(modifiedResponse, HttpStatus.OK);
    }
}
