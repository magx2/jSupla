package pl.grzeslowski.jsupla.protocol.api;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.grzeslowski.jsupla.protocol.api.calltypes.ServerDeviceCallType.SUPLA_SD_CALL_SET_SUPLAN_SOURCE_ASSOCIATION;
import static pl.grzeslowski.jsupla.protocol.api.calltypes.ServerDeviceCallType.SUPLA_SD_CALL_SUPLAN_DEVICE_IDENTITIES;

import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import pl.grzeslowski.jsupla.protocol.api.decoders.DecoderFactoryImpl;
import pl.grzeslowski.jsupla.protocol.api.encoders.EncoderFactoryImpl;
import pl.grzeslowski.jsupla.protocol.api.structs.sd.SuplaDeviceIdentities;
import pl.grzeslowski.jsupla.protocol.api.structs.sd.SuplaSetSuplanSourceAssociation;

class SuplanCodecTest {
    @Test
    void shouldEncodeOnlyTheAnnouncedChannelIds() {
        byte[] payload = HexFormat.of().parseHex("0403020102000000080706050c0b0a09");
        SuplaDeviceIdentities identities =
                DecoderFactoryImpl.INSTANCE
                        .<SuplaDeviceIdentities>getDecoder(SUPLA_SD_CALL_SUPLAN_DEVICE_IDENTITIES)
                        .decode(payload);

        assertThat(identities.deviceId()).isEqualTo(0x01020304);
        assertThat(identities.channelId()).containsExactly(0x05060708, 0x090a0b0c);
        assertThat(identities.protoSize()).isEqualTo(payload.length);
        assertThat(EncoderFactoryImpl.INSTANCE.getEncoder(identities).encode(identities))
                .containsExactly(payload);
    }

    @Test
    void shouldEncodeOnlyTheAnnouncedSourceAssociationAclEntries() {
        byte[] payload =
                HexFormat.of()
                        .parseHex(
                                "010200000000000000010300000001040000000500000006000000"
                                        + "07000000010100"
                                        + "010800000003");
        SuplaSetSuplanSourceAssociation association =
                DecoderFactoryImpl.INSTANCE
                        .<SuplaSetSuplanSourceAssociation>getDecoder(
                                SUPLA_SD_CALL_SET_SUPLAN_SOURCE_ASSOCIATION)
                        .decode(payload);

        assertThat(association.callType()).isEqualTo(SUPLA_SD_CALL_SET_SUPLAN_SOURCE_ASSOCIATION);
        assertThat(association.acl()).hasSize(1);
        assertThat(association.acl()[0].resourceId()).isEqualTo(8L);
        assertThat(association.protoSize()).isEqualTo(payload.length);
        assertThat(EncoderFactoryImpl.INSTANCE.getEncoder(association).encode(association))
                .containsExactly(payload);
    }
}
