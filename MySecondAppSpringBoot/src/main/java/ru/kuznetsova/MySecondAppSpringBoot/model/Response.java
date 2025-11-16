package ru.kuznetsova.MySecondAppSpringBoot.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder

public class Response {
    /**
     * Уникальный идентификатор сообщения
     */
    private String uid;

    /**
     * Уникальный идентификатор операции
     */
    private String operationUid;

    /**
     * Время создания сообщения
     */
    private String systemTime;

    /**
     * Результат операции: SUCCESS или FAILED
     */
    private Codes code;

    /**
     * Код ошибки
     */
    private ErrorCodes errorCode;

    /**
     * Сообщение об ошибке (если есть)
     */
    private ErrorMessage errorMessage;

    /**
     * Рассчитанный годовой бонус
     */
    private double annualBonus;

    /**
     * Рассчитанный квартальный бонус (только для менеджеров)
     */
    private double quarterlyBonus;

}
