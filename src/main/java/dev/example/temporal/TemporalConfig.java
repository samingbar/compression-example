package dev.example.temporal;

import dev.example.temporal.codec.ZstdPayloadCodec;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.common.converter.CodecDataConverter;
import io.temporal.common.converter.DataConverter;
import io.temporal.common.converter.DefaultDataConverter;
import java.util.List;

public final class TemporalConfig {
  public static final String TASK_QUEUE = "zstd-greeting-task-queue";

  private static final DataConverter ZSTD_DATA_CONVERTER =
      new CodecDataConverter(
          DefaultDataConverter.STANDARD_INSTANCE, List.of(new ZstdPayloadCodec()));

  private TemporalConfig() {}

  public static DataConverter dataConverter() {
    return ZSTD_DATA_CONVERTER;
  }

  public static WorkflowClientOptions clientOptions() {
    return WorkflowClientOptions.newBuilder()
        .setDataConverter(ZSTD_DATA_CONVERTER)
        .build();
  }
}

