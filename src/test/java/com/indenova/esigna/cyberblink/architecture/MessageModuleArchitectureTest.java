package com.indenova.esigna.cyberblink.architecture;

import com.indenova.esigna.cyberblink.domain.message.MessageRecord;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class MessageModuleArchitectureTest {

    @Test
    void domainClassesDoNotDependOnSpringOrAdapters() {
    var forbiddenPackagePrefixes = new String[] {
        "org.springframework.",
        "jakarta.persistence.",
        "com.indenova.esigna.cyberblink.adapters."
    };

    for (var field : MessageRecord.class.getDeclaredFields()) {
        var typeName = field.getType().getName();
        assertThat(Arrays.stream(forbiddenPackagePrefixes).noneMatch(typeName::startsWith)).isTrue();
    }
    }

    @Test
    void messageRecordDoesNotExposePlaintextFieldNames() {
        assertThat(Arrays.stream(MessageRecord.class.getDeclaredFields())
                .map(field -> field.getName().toLowerCase())
                .noneMatch(name -> name.contains("plain") || name.contains("text"))).isTrue();
    }
}