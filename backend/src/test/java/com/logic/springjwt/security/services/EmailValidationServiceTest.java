package com.logic.springjwt.security.services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailValidationServiceTest {

    private static class StubMxEmailValidationService extends EmailValidationService {
        private final boolean mxValid;

        StubMxEmailValidationService(boolean mxValid) {
            this.mxValid = mxValid;
            setMxCheckEnabled(true);
        }

        @Override
        protected boolean hasValidMxRecord(String domain) {
            return mxValid;
        }
    }

    @Test
    void testRejectsMalformedEmailSyntax() {
        EmailValidationService svc = new StubMxEmailValidationService(true);

        assertThrows(IllegalArgumentException.class, () -> svc.validateAndNormalize(null));
        assertThrows(IllegalArgumentException.class, () -> svc.validateAndNormalize(""));
        assertThrows(IllegalArgumentException.class, () -> svc.validateAndNormalize("plainaddress"));
        assertThrows(IllegalArgumentException.class, () -> svc.validateAndNormalize("user@.com"));
        assertThrows(IllegalArgumentException.class, () -> svc.validateAndNormalize(".user@treasury.gov.lk"));
        assertThrows(IllegalArgumentException.class, () -> svc.validateAndNormalize("user..name@treasury.gov.lk"));
        assertThrows(IllegalArgumentException.class, () -> svc.validateAndNormalize("user@domain.c"));
    }

    @Test
    void testBlocksDisposableAndFakeDomains() {
        EmailValidationService svc = new StubMxEmailValidationService(true);

        String[] blockedEmails = {
                "fake@mailinator.com",
                "temp@tempmail.com",
                "user@10minutemail.com",
                "test@guerrillamail.com",
                "foo@yopmail.com",
                "sub@sub.yopmail.com",
                "trash@trashmail.com",
                "inbox@fakeinbox.com",
                "admin@example.com",
                "dev@domain.test",
                "bad@host.invalid"
        };

        for (String email : blockedEmails) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> svc.validateAndNormalize(email),
                    "Expected blocked email to fail: " + email
            );
            assertEquals(EmailValidationService.DISPOSABLE_DOMAIN_MESSAGE, ex.getMessage());
        }
    }

    @Test
    void testRejectsDomainWithoutMxRecord() {
        EmailValidationService svc = new StubMxEmailValidationService(false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> svc.validateAndNormalize("officer@nonexistent-domain-xyz.lk")
        );
        assertEquals(EmailValidationService.INVALID_MX_DOMAIN_MESSAGE, ex.getMessage());
    }

    @Test
    void testAcceptsValidOfficialEmailWithMxRecord() {
        EmailValidationService svc = new StubMxEmailValidationService(true);

        String normalized = svc.validateAndNormalize("  Officer.Name@Treasury.Gov.LK  ");
        assertEquals("officer.name@treasury.gov.lk", normalized);
    }
}
