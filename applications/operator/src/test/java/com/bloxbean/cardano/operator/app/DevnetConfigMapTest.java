package com.bloxbean.cardano.operator.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.fabric8.kubernetes.api.model.ConfigMap;
import io.fabric8.kubernetes.api.model.ObjectMetaBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DevnetConfigMapTest {

    @Test
    void includesDijkstraGenesisForNode11() throws Exception {
        CardanoNode cardanoNode = new CardanoNode();
        cardanoNode.setMetadata(new ObjectMetaBuilder()
                .withName("devnet-node")
                .withNamespace("default")
                .withCreationTimestamp("2026-12-23T12:56:45Z")
                .build());

        ConfigMap configMap = new DevnetConfigMap().desired(cardanoNode, null);

        assertTrue(configMap.getData().containsKey("dijkstra-genesis.json"));
        assertTrue(configMap.getData().get("configuration.json")
                .contains("\"DijkstraGenesisFile\": \"dijkstra-genesis.json\""));
        assertEquals("""
                {
                  "maxRefScriptSizePerBlock": 1048576,
                  "maxRefScriptSizePerTx": 204800,
                  "refScriptCostStride": 25600,
                  "refScriptCostMultiplier": 1.2
                }
                """, configMap.getData().get("dijkstra-genesis.json"));

        ObjectMapper objectMapper = new ObjectMapper();
        var configuration = objectMapper.readTree(configMap.getData().get("configuration.json"));
        var shelleyGenesis = objectMapper.readTree(configMap.getData().get("shelley-genesis.json"));
        var alonzoGenesis = objectMapper.readTree(configMap.getData().get("alonzo-genesis.json"));
        var conwayGenesis = objectMapper.readTree(configMap.getData().get("conway-genesis.json"));

        assertEquals(false, configuration.get("TraceChainSyncClient").asBoolean());
        assertEquals(11, shelleyGenesis.at("/protocolParams/protocolVersion/major").asInt());
        assertEquals(62, shelleyGenesis.at("/maxKESEvolutions").asInt());
        assertEquals(10000000, shelleyGenesis.at("/slotsPerKESPeriod").asLong());
        assertEquals(72000000, alonzoGenesis.at("/maxBlockExUnits/exUnitsMem").asLong());
        assertEquals(16500000, alonzoGenesis.at("/maxTxExUnits/exUnitsMem").asLong());
        assertEquals(175, alonzoGenesis.at("/costModels/PlutusV2").size());
        assertEquals(251, conwayGenesis.at("/plutusV3CostModel").size());
        assertEquals(0, conwayGenesis.at("/committee/threshold/numerator").asInt());
        assertEquals(1, conwayGenesis.at("/committee/threshold/denominator").asInt());
    }
}
