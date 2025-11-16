package ru.kuznetsova.MySecondAppSpringBoot.service;

import org.springframework.stereotype.Service;
import ru.kuznetsova.MySecondAppSpringBoot.model.Positions;

@Service
public class AnnualBonusServiceImpl implements AnnualBonusService {

    @Override
    public double calculate(Positions positions, double salary, double bonus, int workDays) {

        int year = java.time.LocalDate.now().getYear();
        int daysInYear = java.time.Year.isLeap(year) ? 366 : 365;

        return salary * bonus * daysInYear * positions.getPositionCoefficient() / workDays;
    }

    @Override
    public double calculateQuarterBonus(Positions position, double salary, double bonus) {

        if (!position.isManager()) {
            throw new IllegalArgumentException("Квартальная премия доступна только для менеджеров");
        }

        // 25% годовой премии как пример
        return salary * bonus * position.getPositionCoefficient() * 0.25;
    }

}
