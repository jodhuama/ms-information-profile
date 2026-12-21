package ofju.information.profile.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import ofju.information.profile.service.LegalBasisCriteria;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileValidationTest {

    private Validator validator;
    private jakarta.validation.ValidatorFactory factory;

    @BeforeEach
    void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterEach
    void tearDown() {
        factory.close();
    }

    @Test
    void legalBasisListRejectsOffsetOutOfRange() {
        Set<ConstraintViolation<LegalBasisCriteria>> v = validator.validate(
                new LegalBasisCriteria(null, null, 20, 10001));

        assertTrue(v.stream().anyMatch(c -> c.getMessage().equals(ProfileRules.MSG_OFFSET)));
    }
}
