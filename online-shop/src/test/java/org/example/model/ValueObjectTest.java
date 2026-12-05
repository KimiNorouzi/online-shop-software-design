package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.model.catalog.PriceRange;
import org.example.model.catalog.SearchQuery;
import org.example.model.catalog.Stock;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.review.Rating;
import org.example.model.review.ReviewText;
import org.example.model.review.ReviewerName;
import org.example.model.user.Email;
import org.example.model.user.PasswordPolicy;
import org.example.model.user.PhoneNumber;
import org.junit.jupiter.api.Test;

class ValueObjectTest {

    @Test
    void moneyRejectsNegativeAmounts() {
        assertThrows(DomainException.class, () -> Money.of(-1));
        assertThrows(DomainException.class, () -> Money.of(5).minus(Money.of(6)));
    }

    @Test
    void moneyArithmeticIsExact() {
        Money total = Money.of(1_000).times(new Quantity(3)).plus(Money.of(500));
        assertEquals(Money.of(3_500), total);
    }

    @Test
    void quantityMustBePositive() {
        assertThrows(DomainException.class, () -> new Quantity(0));
        assertEquals(5, new Quantity(2).plus(new Quantity(3)).value());
    }

    @Test
    void stockCannotDropBelowZero() {
        Stock stock = new Stock(2);
        assertThrows(DomainException.class, () -> stock.decrease(new Quantity(3)));
        assertEquals(0, stock.decrease(new Quantity(2)).units());
        assertThrows(DomainException.class, () -> new Stock(-1));
    }

    @Test
    void emailFormatIsValidatedAndNormalized() {
        assertEquals("ali@example.com", new Email("  Ali@Example.COM ").value());
        assertThrows(DomainException.class, () -> new Email("not-an-email"));
    }

    @Test
    void phoneNumberAcceptsInternationalForm() {
        assertEquals("09121234567", new PhoneNumber("+98 912 123 4567").value());
        assertThrows(DomainException.class, () -> new PhoneNumber("12345"));
    }

    @Test
    void passwordPolicyNeedsLettersAndDigits() {
        assertThrows(DomainException.class, () -> PasswordPolicy.validate("short1"));
        assertThrows(DomainException.class, () -> PasswordPolicy.validate("onlyletters"));
        PasswordPolicy.validate("letters123");
    }

    @Test
    void ratingMustBeBetweenOneAndFive() {
        assertThrows(DomainException.class, () -> new Rating(0));
        assertThrows(DomainException.class, () -> new Rating(6));
        assertEquals(5, new Rating(5).stars());
    }

    @Test
    void searchQueryIsLimitedToOneHundredCharacters() {
        assertThrows(DomainException.class, () -> new SearchQuery("x".repeat(101)));
        assertThrows(DomainException.class, () -> new SearchQuery("   "));
        assertEquals("laptop", new SearchQuery(" laptop ").text());
    }

    @Test
    void priceRangeMinimumCannotExceedMaximum() {
        assertThrows(DomainException.class, () -> new PriceRange(Money.of(10), Money.of(5)));
        PriceRange range = new PriceRange(Money.of(5), null);
        assertTrue(range.contains(Money.of(1_000_000)));
        assertFalse(range.contains(Money.of(4)));
    }

    @Test
    void reviewTextAndPublicNameProtectThePlatform() {
        assertThrows(DomainException.class, () -> new ReviewText(""));
        assertThrows(DomainException.class, () -> new ReviewText("x".repeat(501)));
        assertEquals("Kimia N.", ReviewerName.fromFullName("Kimia Norouzi").value());
    }
}
