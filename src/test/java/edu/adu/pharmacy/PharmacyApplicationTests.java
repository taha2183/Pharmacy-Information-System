package edu.adu.pharmacy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PharmacyApplicationTests {
    @Test void medicineInputRecordCanBeCreated() {
        var medicine = new PharmacyController.MedicineInput("Paracetamol", "869000000001", 25.50, false);
        assertEquals("Paracetamol", medicine.name());
        assertEquals(25.50, medicine.unitPrice());
        assertFalse(medicine.prescriptionRequired());
    }
    @Test void saleLineCarriesMedicineAndPositiveQuantity() {
        var line = new PharmacyController.SaleLine(1, 3);
        assertEquals(1, line.medicineId());
        assertTrue(line.quantity() > 0);
    }
    @Test void demoAdministratorPasswordIsAcceptedAndWrongPasswordRejected() {
        assertTrue(AuthService.passwordMatches("admin123", "admin123"));
        assertFalse(AuthService.passwordMatches("wrong-password", "admin123"));
    }
}
