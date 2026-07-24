# Temporal Java payload compression with Zstandard level 3

This is a minimal Temporal Java workflow and activity with a custom `PayloadCodec`. The activity
calls a `GreetingApiClient`; the worker injects `MockGreetingApiClient`, so the example does not
make a real network request. The codec:

- serializes values with Temporal's default data converter;
- compresses the complete serialized `Payload` protobuf with Zstandard level 3;
- marks compressed payloads as `binary/zstd`;
- leaves a payload unchanged when compression would make it larger; and
- restores the original payload data and metadata before normal deserialization.

Both the worker and workflow starter use the same `CodecDataConverter`. In a real deployment,
every Temporal client and worker that reads these payloads must be configured with the codec.

## Prerequisites

- Java 17+
- Maven 3.9+
- Temporal CLI

## Run it

Start a local Temporal development server:

```bash
temporal server start-dev
```

In a second terminal, start the worker:

```bash
mvn -q compile exec:java -Dexec.mainClass=dev.example.temporal.WorkerApp
```

In a third terminal, start a workflow:

```bash
mvn -q compile exec:java \
  -Dexec.mainClass=dev.example.temporal.StarterApp \
  -Dexec.args="Ada"
```

The starter deliberately sends and receives repetitive text so the payloads compress well. In the
Temporal Web UI at <http://localhost:8233>, compressed history payloads have the encoding
`binary/zstd`. The UI cannot display their decoded value unless it is configured with a compatible
codec server.

Run the codec tests with:

```bash
mvn test
```

## Important files

- `ZstdPayloadCodec.java`: custom Zstandard codec
- `TemporalConfig.java`: shared codec/data-converter configuration
- `GreetingWorkflow.java`: workflow contract
- `GreetingWorkflowImpl.java`: workflow implementation
- `GreetingActivities.java`: activity contract
- `GreetingActivitiesImpl.java`: activity implementation and API call boundary
- `MockGreetingApiClient.java`: local stand-in for an external API
- `WorkerApp.java`: worker process
- `StarterApp.java`: workflow client
