package pl.grzeslowski.jsupla.protocol.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import pl.grzeslowski.jsupla.protocol.api.decoders.ChannelConfigActionTriggerDecoder;
import pl.grzeslowski.jsupla.protocol.api.decoders.ChannelConfigExtendedWeeklyScheduleDecoder;
import pl.grzeslowski.jsupla.protocol.api.encoders.ChannelConfigActionTriggerEncoder;
import pl.grzeslowski.jsupla.protocol.api.encoders.ChannelConfigExtendedWeeklyScheduleEncoder;

class ChannelConfigCodecTest {
    @Test
    void shouldPreserveTheFourByteActionTriggerConfig() {
        byte[] bytes = HexFormat.of().parseHex("04030201");
        var config = ChannelConfigActionTriggerDecoder.INSTANCE.decode(bytes);

        assertThat(config.activeActions()).isEqualTo(0x01020304L);
        assertThat(ChannelConfigActionTriggerEncoder.INSTANCE.encode(config))
                .containsExactly(bytes);
    }

    @Test
    void shouldReadSchedulePayloadAfterTheExtendedHeader() {
        byte[] bytes = HexFormat.of().parseHex("01120200010003000000000000000000aabbccddff");
        var config = ChannelConfigExtendedWeeklyScheduleDecoder.INSTANCE.decode(bytes);

        assertThat(config.headerExtension()).containsExactly((short) 0xaa, (short) 0xbb);
        assertThat(config.payload()).containsExactly((short) 0xcc, (short) 0xdd, (short) 0xff);
        assertThat(ChannelConfigExtendedWeeklyScheduleEncoder.INSTANCE.encode(config))
                .containsExactly(bytes);
    }
}
