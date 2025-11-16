package ru.kuznetsova.MySecondAppSpringBoot.service;

import ru.kuznetsova.MySecondAppSpringBoot.model.Positions;

public interface AnnualBonusService {

    double calculate(Positions positions, double salary, double bonus, int workDays);
    double calculateQuarterBonus(Positions position, double salary, double bonus);
}
