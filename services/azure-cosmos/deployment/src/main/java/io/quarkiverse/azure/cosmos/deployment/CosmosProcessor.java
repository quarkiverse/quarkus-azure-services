package io.quarkiverse.azure.cosmos.deployment;

import java.util.stream.Stream;

import io.quarkiverse.azure.cosmos.runtime.CosmosClientProducer;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.ExtensionSslNativeSupportBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.nativeimage.ReflectiveClassBuildItem;
import io.quarkus.deployment.builditem.nativeimage.RuntimeInitializedClassBuildItem;

public class CosmosProcessor {

    static final String FEATURE = "azure-cosmos";

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    AdditionalBeanBuildItem producer() {
        return new AdditionalBeanBuildItem(CosmosClientProducer.class);
    }

    @BuildStep
    ExtensionSslNativeSupportBuildItem activateSslNativeSupport() {
        return new ExtensionSslNativeSupportBuildItem(FEATURE);
    }

    @BuildStep
    void runtimeInitializedClasses(BuildProducer<RuntimeInitializedClassBuildItem> runtimeInitializedClasses) {
        Stream.of(
                "reactor.netty.http.client.HttpClientSecure",
                "reactor.netty.tcp.TcpClientSecure",
                reactor.netty.ReactorNetty.class.getName(),
                "reactor.netty.ConnectionObserver$State",

                com.azure.cosmos.implementation.cpu.CpuMemoryReader.class.getName(),
                com.azure.cosmos.implementation.cpu.CpuMemoryMonitor.class.getName(),
                com.azure.cosmos.implementation.cpu.CpuLoad.class.getName(),
                com.azure.cosmos.implementation.cpu.CpuLoadHistory.class.getName(),
                com.azure.cosmos.implementation.directconnectivity.rntbd.RntbdClientChannelPool.class.getName(),
                "com.azure.cosmos.implementation.directconnectivity.rntbd.RntbdHealthCheckRequest",
                com.azure.cosmos.implementation.directconnectivity.rntbd.RntbdRequestManager.class.getName(),
                "com.azure.cosmos.implementation.directconnectivity.rntbd.RntbdServiceEndpoint$RntbdEndpointMonitoringProvider",
                com.azure.cosmos.implementation.CosmosSchedulers.class.getName(),
                // holds a static cached Mono subscribed on Schedulers.boundedElastic(), which starts a thread
                com.azure.cosmos.implementation.clienttelemetry.ClientTelemetry.class.getName())
                .map(RuntimeInitializedClassBuildItem::new)
                .forEach(runtimeInitializedClasses::produce);
    }

    @BuildStep
    void reflectiveClasses(BuildProducer<ReflectiveClassBuildItem> reflectiveClasses) {

        reflectiveClasses.produce(ReflectiveClassBuildItem.builder(
                com.azure.cosmos.implementation.DatabaseAccount.class.getName(),
                com.azure.cosmos.implementation.DocumentCollection.class.getName(),
                com.azure.cosmos.implementation.RetryContext.class.getName(),
                com.azure.cosmos.implementation.perPartitionCircuitBreaker.PartitionLevelCircuitBreakerConfig.class.getName(),
                "com.azure.cosmos.implementation.ClientSideRequestStatistics$StoreResponseStatistics",
                "com.azure.cosmos.implementation.routing.PartitionKeyInternal$PartitionKeyInternalJsonSerializer",
                com.azure.cosmos.models.PartitionKeyDefinition.class.getName(),
                com.azure.cosmos.models.PartitionKind.class.getName(),
                com.azure.cosmos.models.UniqueKeyPolicy.class.getName(),
                "io.netty.channel.epoll.EpollSocketChannel").methods().build());

    }
}
