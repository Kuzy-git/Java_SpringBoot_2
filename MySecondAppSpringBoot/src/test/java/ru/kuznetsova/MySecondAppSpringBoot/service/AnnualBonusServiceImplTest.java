package ru.kuznetsova.MySecondAppSpringBoot.service;

import org.junit.jupiter.api.Test;
import ru.kuznetsova.MySecondAppSpringBoot.model.Positions;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnnualBonusServiceImplTest {

    @Test
    void calculate() {

        // given
        Positions position = Positions.HR;
        double bonus = 2.0;
        int workDays = 243;
        double salary = 10000.00;

        // when
        double result = new AnnualBonusServiceImpl().calculate(position, salary, bonus, workDays);

        // then
        double expected = 360493.8271604938;
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void calculateQuarterBonus() {

        AnnualBonusServiceImpl service = new AnnualBonusServiceImpl();

        // -------- тест 1: менеджер --------
        Positions positionManager = Positions.CTO; // менеджер
        double salary = 10000.0;
        double bonus = 2.0;

        double result = service.calculateQuarterBonus(positionManager, salary, bonus);

        double expected = salary * bonus * positionManager.getPositionCoefficient() * 0.25;
        assertThat(result).isEqualTo(expected);

        // -------- тест 2: не менеджер --------
        Positions nonManager = Positions.DEV; // isManager == false

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateQuarterBonus(nonManager, salary, bonus)
        );
    }
}