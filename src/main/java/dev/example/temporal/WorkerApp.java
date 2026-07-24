package dev.example.temporal;

import dev.example.temporal.activity.GreetingActivitiesImpl;
import dev.example.temporal.api.MockGreetingApiClient;
import dev.example.temporal.workflow.GreetingWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;

public final class WorkerApp {
  private WorkerApp() {}

  public static void main(String[] args) throws InterruptedException {
    WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
    WorkflowClient client =
        WorkflowClient.newInstance(service, TemporalConfig.clientOptions());
    WorkerFactory factory = WorkerFactory.newInstance(client);
    Worker worker = factory.newWorker(TemporalConfig.TASK_QUEUE);
    worker.registerWorkflowImplementationTypes(GreetingWorkflowImpl.class);
    worker.registerActivitiesImplementations(
        new GreetingActivitiesImpl(new MockGreetingApiClient()));

    Runtime.getRuntime()
        .addShutdownHook(
            new Thread(
                () -> {
                  factory.shutdown();
                  service.shutdown();
                }));

    factory.start();
    System.out.println("Worker started on task queue: " + TemporalConfig.TASK_QUEUE);
    Thread.currentThread().join();
  }
}
