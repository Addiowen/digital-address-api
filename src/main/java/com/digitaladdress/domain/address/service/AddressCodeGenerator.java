package com.digitaladdress.domain.address.service;

import com.digitaladdress.domain.address.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class AddressCodeGenerator {

    // Omit visually ambiguous characters: 0, O, 1, I, L
    private static final String SAFE_CHARS = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final int    RANDOM_LEN = 5;
    private static final int    MAX_RETRIES = 5;

    private final AddressRepository addressRepository;
    private final SecureRandom      secureRandom = new SecureRandom();

    // Kenya county codes (abbreviated from official 47 county list)
    private static final Map<String, String> COUNTY_CODES = Map.ofEntries(
        Map.entry("nairobi",        "NRB"),
        Map.entry("mombasa",        "MSA"),
        Map.entry("kisumu",         "KSM"),
        Map.entry("nakuru",         "NKR"),
        Map.entry("uasin gishu",    "UGS"),
        Map.entry("kiambu",         "KBU"),
        Map.entry("machakos",       "MKS"),
        Map.entry("kajiado",        "KJD"),
        Map.entry("muranga",        "MRG"),
        Map.entry("nyeri",          "NYR"),
        Map.entry("meru",           "MRU"),
        Map.entry("kilifi",         "KLF"),
        Map.entry("kwale",          "KWL"),
        Map.entry("taita taveta",   "TTA"),
        Map.entry("makueni",        "MKN"),
        Map.entry("embu",           "EMB"),
        Map.entry("kirinyaga",      "KRG"),
        Map.entry("nyandarua",      "NDR"),
        Map.entry("laikipia",       "LKP"),
        Map.entry("samburu",        "SBR"),
        Map.entry("trans nzoia",    "TNZ"),
        Map.entry("west pokot",     "WPK"),
        Map.entry("elgeyo marakwet","EGM"),
        Map.entry("nandi",          "NND"),
        Map.entry("baringo",        "BRG"),
        Map.entry("kericho",        "KRC"),
        Map.entry("bomet",          "BMT"),
        Map.entry("kakamega",       "KKM"),
        Map.entry("vihiga",         "VHG"),
        Map.entry("bungoma",        "BGM"),
        Map.entry("busia",          "BSA"),
        Map.entry("siaya",          "SYA"),
        Map.entry("homa bay",       "HBA"),
        Map.entry("migori",         "MGR"),
        Map.entry("kisii",          "KSI"),
        Map.entry("nyamira",        "NYM"),
        Map.entry("narok",          "NRK"),
        Map.entry("garissa",        "GRS"),
        Map.entry("wajir",          "WJR"),
        Map.entry("mandera",        "MND"),
        Map.entry("marsabit",       "MSB"),
        Map.entry("isiolo",         "ISL"),
        Map.entry("tharaka nithi",  "TRN"),
        Map.entry("kitui",          "KTU"),
        Map.entry("tana river",     "TNR"),
        Map.entry("lamu",           "LMU"),
        Map.entry("turkana",        "TRK")
    );

    private static final Map<String, String> SUBCOUNTY_CODES = Map.ofEntries(
        Map.entry("kasarani",        "KAS"),
        Map.entry("westlands",       "WES"),
        Map.entry("langata",         "LAN"),
        Map.entry("embakasi east",   "EBE"),
        Map.entry("embakasi west",   "EBW"),
        Map.entry("embakasi north",  "EBN"),
        Map.entry("embakasi south",  "EBS"),
        Map.entry("embakasi central","EBC"),
        Map.entry("roysambu",        "ROY"),
        Map.entry("dagoretti north", "DGN"),
        Map.entry("dagoretti south", "DGS"),
        Map.entry("starehe",         "STR"),
        Map.entry("makadara",        "MAK"),
        Map.entry("kibra",           "KIB"),
        Map.entry("mathare",         "MTH"),
        Map.entry("ruaraka",         "RRK"),
        Map.entry("njiru",           "NJR"),
        Map.entry("kamukunji",       "KMK")
    );

    /**
     * Generates a unique address code in the format: {COUNTY}-{SUBCOUNTY}-{RANDOM}
     * e.g., NRB-KAS-04F3A
     *
     * Retries on collision (extremely rare given 31^5 = 28.6M combinations per prefix).
     */
    public String generate(String county, String subCounty) {
        String countyCode    = resolveCode(COUNTY_CODES, county, 3);
        String subCountyCode = resolveCode(SUBCOUNTY_CODES, subCounty, 3);

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            String code = countyCode + "-" + subCountyCode + "-" + randomSegment(RANDOM_LEN);
            if (!addressRepository.existsByAddressCode(code)) {
                return code;
            }
            log.warn("Address code collision (attempt {}): {}", attempt + 1, code);
        }

        // Extend to 7 chars as fallback (virtually impossible to collide)
        return countyCode + "-" + subCountyCode + "-" + randomSegment(7);
    }

    private String resolveCode(Map<String, String> map, String input, int len) {
        if (input == null || input.isBlank()) return "UNK";
        String found = map.get(input.toLowerCase().trim());
        if (found != null) return found;

        // Derive from input: uppercase, strip vowels, pad/trim
        String derived = input.toUpperCase()
                              .replaceAll("[AEIOU\\s\\-]", "")
                              .concat("XXX");
        return derived.substring(0, Math.min(len, derived.length()));
    }

    private String randomSegment(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(SAFE_CHARS.charAt(secureRandom.nextInt(SAFE_CHARS.length())));
        }
        return sb.toString();
    }
}
