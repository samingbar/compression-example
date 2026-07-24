package dev.example.temporal;

import dev.example.temporal.workflow.GreetingWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import java.util.UUID;

public final class StarterApp {
  private StarterApp() {}

  public static void main(String[] args) {
    WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
    try {
      WorkflowClient client =
          WorkflowClient.newInstance(service, TemporalConfig.clientOptions());
      GreetingWorkflow workflow =
          client.newWorkflowStub(
              GreetingWorkflow.class,
              WorkflowOptions.newBuilder()
                  .setWorkflowId("zstd-greeting-" + UUID.randomUUID())
                  .setTaskQueue(TemporalConfig.TASK_QUEUE)
                  .build());

      String name = args.length == 0 ? "Temporal" : String.join(" ", args);
      String request =
          ("Hello " + name + "! This text compresses very well with Zstandard. ").repeat(250);

      System.out.println("Starting workflow with " + request.length() + " input characters.");
      String result = workflow.greet(request);
      System.out.println("Workflow result has " + result.length() + " characters.");
      System.out.println(result.substring(0, Math.min(100, result.length())) + "...");
    } finally {
      service.shutdown();
    }
  }
}

