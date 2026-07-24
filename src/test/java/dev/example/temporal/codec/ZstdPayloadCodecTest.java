package dev.example.temporal.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.protobuf.ByteString;
import io.temporal.api.common.v1.Payload;
import io.temporal.common.converter.DefaultDataConverter;
import io.temporal.common.converter.EncodingKeys;
import io.temporal.payload.codec.PayloadCodecException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ZstdPayloadCodecTest {
  private final ZstdPayloadCodec codec = new ZstdPayloadCodec();

  @Test
  void compressesAndRestoresPayloadExactly() {
    String value = "highly-compressible-temporal-payload-".repeat(1_000);
    Payload original = DefaultDataConverter.STANDARD_INSTANCE.toPayload(value).orElseThrow();

    Payload encoded = codec.encode(List.of(original)).get(0);
    Payload decoded = codec.decode(List.of(encoded)).get(0);

    assertEquals(
        "binary/zstd",
        encoded
            .getMetadataOrThrow(EncodingKeys.METADATA_ENCODING_KEY)
            .toStringUtf8());
    assertEquals(original, decoded);
  }

  @Test
  void leavesPayloadUnchangedWhenCompressionWouldMakeItLarger() {
    Payload original =
        Payload.newBuilder().setData(ByteString.copyFromUtf8("x")).build();

    Payload encoded = codec.encode(List.of(original)).get(0);

    assertSame(original, encoded);
  }

  @Test
  void rejectsMalformedZstdPayload() {
    Payload malformed =
        Payload.newBuilder()
            .putMetadata(
                EncodingKeys.METADATA_ENCODING_KEY,
                ByteString.copyFromUtf8("binary/zstd"))
            .setData(ByteString.copyFromUtf8("not-zstd"))
            .build();

    assertThrows(
        PayloadCodecException.class, () -> codec.decode(List.of(malformed)));
  }
}

