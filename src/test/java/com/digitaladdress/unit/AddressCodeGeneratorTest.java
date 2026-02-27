package com.digitaladdress.unit;

import com.digitaladdress.domain.address.repository.AddressRepository;
import com.digitaladdress.domain.address.service.AddressCodeGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressCodeGeneratorTest {

    @Mock AddressRepository addressRepository;

    AddressCodeGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new AddressCodeGenerator(addressRepository);
        when(addressRepository.existsByAddressCode(anyString())).thenReturn(false);
    }

    @Test
    @DisplayName("Generated code should match expected format")
    void shouldGenerateCorrectFormat() {
        String code = generator.generate("Nairobi", "Kasarani");
        assertTrue(code.matches("NRB-KAS-[A-Z0-9]{5}"),
            "Code should match NRB-KAS-XXXXX but was: " + code);
    }

    @Test
    @DisplayName("Unknown county/subcounty should produce fallback code")
    void shouldHandleUnknownCounty() {
        String code = generator.generate("Unknown County", "Unknown SubCounty");
        assertNotNull(code);
        assertTrue(code.contains("-"), "Code should still contain separators");
    }

    @RepeatedTest(100)
    @DisplayName("Generated codes should not contain ambiguous characters")
    void shouldNotContainAmbiguousCharacters() {
        String code = generator.generate("Nairobi", "Westlands");
        String randomPart = code.split("-")[2];
        assertFalse(randomPart.contains("0"), "Should not contain 0");
        assertFalse(randomPart.contains("O"), "Should not contain O");
        assertFalse(randomPart.contains("1"), "Should not contain 1");
        assertFalse(randomPart.contains("I"), "Should not contain I");
        assertFalse(randomPart.contains("L"), "Should not contain L");
    }

    @Test
    @DisplayName("Codes generated should be unique across 1000 iterations")
    void shouldGenerateUniqueCodes() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            String code = generator.generate("Nairobi", "Kasarani");
            assertTrue(codes.add(code), "Duplicate code generated: " + code);
        }
    }
}
