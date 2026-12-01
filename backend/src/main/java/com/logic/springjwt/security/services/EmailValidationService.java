package com.logic.springjwt.security.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.naming.Context;
import javax.naming.NameNotFoundException;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.util.Hashtable;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validates CMS user email addresses against:
 * 1. Strict RFC 5322 syntax rules
 * 2. Known disposable / temporary / test email domain denylist
 * 3. Live DNS MX record lookup (via JDK JNDI DNS provider) to ensure an active mail exchanger exists
 */
@Service
public class EmailValidationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailValidationService.class);

    public static final String INVALID_SYNTAX_MESSAGE =
            "Invalid email address format. Please provide an active official email address.";
    public static final String DISPOSABLE_DOMAIN_MESSAGE =
            "Disposable, temporary, or fake email domains are not allowed. Please provide an active official email address.";
    public static final String INVALID_MX_DOMAIN_MESSAGE =
            "Invalid or non-existent email domain. Please provide an active official email address.";

    // RFC 5322 compliant email pattern with strict domain & TLD validation
    private static final Pattern RFC_5322_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)+$"
    );

    private static final Pattern VALID_TLD_PATTERN = Pattern.compile("^[a-zA-Z]{2,24}$");

    private static final Set<String> RESERVED_TLDS = Set.of(
            "test", "example", "invalid", "localhost", "local", "internal", "fake"
    );

    private static final Set<String> BLOCKED_DOMAINS = Set.of(
            // Disposable / temporary email providers
            "tempmail.com",
            "temp-mail.org",
            "temp-mail.io",
            "tempmailo.com",
            "tempinbox.com",
            "mailinator.com",
            "mailinator.net",
            "mailinator.org",
            "10minutemail.com",
            "10minutemail.net",
            "10minutemail.org",
            "10minemail.com",
            "guerrillamail.com",
            "guerrillamail.org",
            "guerrillamail.net",
            "guerrillamail.biz",
            "guerrillamail.de",
            "guerrillamailblock.com",
            "sharklasers.com",
            "grr.la",
            "pokemail.net",
            "spam4.me",
            "yopmail.com",
            "yopmail.fr",
            "yopmail.net",
            "cool.fr.nf",
            "jetable.fr.nf",
            "trashmail.com",
            "trashmail.net",
            "trashmail.me",
            "trashmail.org",
            "fakeinbox.com",
            "fakemail.net",
            "fakeemail.com",
            "fakeemail.net",
            "dispostable.com",
            "maildrop.cc",
            "getnada.com",
            "nada.email",
            "throwawaymail.com",
            "throwaway.email",
            "mohmal.com",
            "mintemail.com",
            "mailnesia.com",
            "mytemp.email",
            "emailondeck.com",
            "burnermail.io",
            "getairmail.com",
            "discard.email",
            "mailcatch.com",
            "harakirimail.com",
            "anonbox.net",
            "bccto.me",
            "crazymailing.com",
            "mailtemp.info",
            "minuteinbox.com",
            "tempr.email",
            "dropmail.me",
            "inboxkitten.com",
            "moakt.com",
            "emailfake.com",
            "generator.email",
            "mail-temp.com",
            "tempail.com",
            "tempmailaddress.com",
            // RFC 2606 / placeholder / test domains
            "example.com",
            "example.org",
            "example.net",
            "example.edu",
            "test.com",
            "test.org",
            "test.net",
            "testing.com",
            "fake.com",
            "dummy.com",
            "invalid.com",
            "localhost.com",
            "nomail.com",
            "noemail.com",
            "abc.com",
            "xyz.com"
    );

    @Value("${dfd.mail.mx-check-enabled:true}")
    private boolean mxCheckEnabled = true;

    @Value("${dfd.mail.dns-timeout-ms:3000}")
    private int dnsTimeoutMs = 3000;

    public void setMxCheckEnabled(boolean mxCheckEnabled) {
        this.mxCheckEnabled = mxCheckEnabled;
    }

    /**
     * Validates and normalizes an email address (trimmed + lowercase).
     * Throws {@link IllegalArgumentException} if syntax, domain policy, or DNS MX lookup fails.
     */
    public String validateAndNormalize(String rawEmail) {
        if (rawEmail == null) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }

        String email = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty() || email.length() > 254) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }

        if (!RFC_5322_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }

        int atIdx = email.lastIndexOf('@');
        if (atIdx <= 0 || atIdx >= email.length() - 1) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }

        String localPart = email.substring(0, atIdx);
        String domain = email.substring(atIdx + 1);

        if (localPart.length() > 64
                || localPart.startsWith(".")
                || localPart.endsWith(".")
                || localPart.contains("..")) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }

        if (domain.length() > 253 || domain.contains("..")) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }

        String[] domainLabels = domain.split("\\.");
        if (domainLabels.length < 2) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }
        String tld = domainLabels[domainLabels.length - 1];
        if (!VALID_TLD_PATTERN.matcher(tld).matches()) {
            throw new IllegalArgumentException(INVALID_SYNTAX_MESSAGE);
        }

        if (isBlockedDomain(domain, tld)) {
            LOGGER.warn("Rejected blocked/disposable email domain '{}' for address '{}'", domain, email);
            throw new IllegalArgumentException(DISPOSABLE_DOMAIN_MESSAGE);
        }

        if (mxCheckEnabled && !hasValidMxRecord(domain)) {
            LOGGER.warn("DNS MX record check failed for domain '{}'", domain);
            throw new IllegalArgumentException(INVALID_MX_DOMAIN_MESSAGE);
        }

        return email;
    }

    public boolean isBlockedDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            return true;
        }
        String normalized = domain.trim().toLowerCase(Locale.ROOT);
        int lastDot = normalized.lastIndexOf('.');
        String tld = lastDot >= 0 ? normalized.substring(lastDot + 1) : normalized;
        return isBlockedDomain(normalized, tld);
    }

    private boolean isBlockedDomain(String domain, String tld) {
        if (RESERVED_TLDS.contains(tld)) {
            return true;
        }
        if (BLOCKED_DOMAINS.contains(domain)) {
            return true;
        }
        // Also block subdomains of any known disposable/fake domain (e.g., sub.mailinator.com)
        for (String blocked : BLOCKED_DOMAINS) {
            if (domain.endsWith("." + blocked)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Performs a live DNS MX lookup using Java JNDI DNS provider.
     * Rejects non-existent domains and RFC 7505 Null MX ("0 .") records.
     */
    protected boolean hasValidMxRecord(String domain) {
        DirContext dirContext = null;
        try {
            Hashtable<String, String> env = new Hashtable<>();
            env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
            env.put("com.sun.jndi.dns.timeout.initial", String.valueOf(dnsTimeoutMs));
            env.put("com.sun.jndi.dns.timeout.retries", "1");

            dirContext = new InitialDirContext(env);
            Attributes attrs = dirContext.getAttributes(domain, new String[]{"MX"});
            Attribute mxAttr = attrs != null ? attrs.get("MX") : null;
            if (mxAttr == null || mxAttr.size() == 0) {
                return false;
            }

            NamingEnumeration<?> records = mxAttr.getAll();
            while (records.hasMore()) {
                Object rec = records.next();
                if (rec == null) {
                    continue;
                }
                String value = rec.toString().trim();
                // RFC 7505 Null MX record ("0 .") explicitly indicates domain does not accept email
                if (value.isEmpty() || value.equals(".") || value.endsWith(" .")) {
                    continue;
                }
                return true;
            }
            return false;
        } catch (NameNotFoundException e) {
            return false;
        } catch (NamingException e) {
            LOGGER.warn("DNS MX lookup error for domain '{}': {}", domain, e.getMessage());
            return false;
        } finally {
            if (dirContext != null) {
                try {
                    dirContext.close();
                } catch (NamingException ignored) {
                }
            }
        }
    }
}
