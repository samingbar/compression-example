package dev.example.temporal.codec;

import com.github.luben.zstd.Zstd;
import com.github.luben.zstd.ZstdInputStream;
import com.google.protobuf.ByteString;
import io.temporal.api.common.v1.Payload;
import io.temporal.common.converter.EncodingKeys;
import io.temporal.payload.codec.PayloadCodec;
import io.temporal.payload.codec.PayloadCodecException;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;

/**
 * Compresses Temporal payloads with Zstandard.
 *
 * <p>The entire serialized Payload protobuf is compressed so its original data and metadata can be
 * restored exactly during decoding. Payloads that would grow after compression are left unchanged.
 */
public final class ZstdPayloadCodec implements PayloadCodec {
  public static final int DEFAULT_COMPRESSION_LEVEL = 3;

  private static final ByteString METADATA_ENCODING_ZSTD =
      ByteString.copyFromUtf8("binary/zstd");

  private final int compressionLevel;

  public ZstdPayloadCodec() {
    this(DEFAULT_COMPRESSION_LEVEL);
  }

  public ZstdPayloadCodec(int compressionLevel) {
    this.compressionLevel = compressionLevel;
  }

  @Nonnull
  @Override
  public List<Payload> encode(@Nonnull List<Payload> payloads) {
    return payloads.stream().map(this::encodePayload).collect(Collectors.toList());
  }

  @Nonnull
  @Override
  public List<Payload> decode(@Nonnull List<Payload> payloads) {
    return payloads.stream().map(this::decodePayload).collect(Collectors.toList());
  }

  private Payload encodePayload(Payload originalPayload) {
    byte[] input = originalPayload.toByteArray();

    final byte[] compressed;
    try {
      compressed = Zstd.compress(input, compressionLevel);
    } catch (RuntimeException e) {
      throw new PayloadCodecException(e);
    }

    if (compressed.length >= input.length) {
      return originalPayload;
    }

    return Payload.newBuilder()
        .putMetadata(EncodingKeys.METADATA_ENCODING_KEY, METADATA_ENCODING_ZSTD)
        .setData(ByteString.copyFrom(compressed))
        .build();
  }

  private Payload decodePayload(Payload encodedPayload) {
    ByteString encoding =
        encodedPayload.getMetadataOrDefault(EncodingKeys.METADATA_ENCODING_KEY, null);
    if (!METADATA_ENCODING_ZSTD.equals(encoding)) {
      return encodedPayload;
    }

    try (ZstdInputStream input = new ZstdInputStream(encodedPayload.getData().newInput())) {
      return Payload.parseFrom(input);
    } catch (IOException | RuntimeException e) {
      throw new PayloadCodecException(e);
    }
  }
}

