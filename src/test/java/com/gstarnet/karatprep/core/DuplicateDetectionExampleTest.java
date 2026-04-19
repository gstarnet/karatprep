package com.gstarnet.karatprep.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DuplicateDetectionExampleTest {

    @Test
    void detectsDuplicateIds() {
        assertThat(DuplicateDetectionExample.duplicateIds(List.of("o1", "o2", "o1", "o3", "o2")))
                .isEqualTo(Set.of("o1", "o2"));
    }
}
