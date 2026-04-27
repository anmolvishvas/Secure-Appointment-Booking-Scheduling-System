package com.project.service;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class ProviderServiceOverlapTest {

    @Test
    void intervalsOverlap_touchingEndExclusive() {
        assertThat(ProviderService.intervalsOverlap(
                LocalTime.of(9, 0), LocalTime.of(10, 0),
                LocalTime.of(10, 0), LocalTime.of(11, 0))).isFalse();
    }

    @Test
    void intervalsOverlap_partial() {
        assertThat(ProviderService.intervalsOverlap(
                LocalTime.of(9, 0), LocalTime.of(10, 30),
                LocalTime.of(10, 0), LocalTime.of(11, 0))).isTrue();
    }
}
