package com.bloxbean.cardano.operator.app;

import com.bloxbean.cardano.yacicli.genesis.config.GenesisConfig;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenesisConfigMergeTest {

    @Test
    void mergeAcceptsFractionalStabilityWindowFactor() {
        GenesisConfig config = new GenesisConfig();

        config.merge(Map.of("stabilityWindowFactor", "0.7"));

        assertEquals(0.7, config.getStabilityWindowFactor());
    }

    @Test
    void mergeLeavesStabilityWindowFactorAloneWhenAbsentOrBlank() {
        GenesisConfig config = new GenesisConfig();

        config.merge(Map.of("securityParam", "80"));
        assertEquals(0.5, config.getStabilityWindowFactor());

        config.merge(Map.of("stabilityWindowFactor", ""));
        assertEquals(0.5, config.getStabilityWindowFactor());
    }

    @Test
    void sharedDefaultsAndTraceSettingAreIncludedInConfigMap() {
        GenesisConfig config = new GenesisConfig();
        Map values = config.getConfigMap();

        assertEquals(62, values.get("maxKESEvolutions"));
        assertEquals(10000000L, values.get("slotsPerKESPeriod"));
        assertEquals(72000000L, values.get("maxBlockExUnitsMem"));
        assertEquals(false, values.get("traceChainSyncClient"));
    }

    @Test
    void traceSettingIsMergedAndCopied() {
        GenesisConfig config = new GenesisConfig();

        config.merge(Map.of("traceChainSyncClient", "true"));

        assertTrue(config.isTraceChainSyncClient());
        assertTrue(config.copy().isTraceChainSyncClient());
        assertFalse(new GenesisConfig().isTraceChainSyncClient());
    }
}
