package io.quarkiverse.azure.app.configuration.deployment;

import java.util.List;

import org.jboss.jandex.DotName;

import com.azure.data.appconfiguration.models.ConfigurationSetting;
import com.azure.json.JsonSerializable;

import io.quarkiverse.azure.app.configuration.AzureAppConfigurationConfigBuilder;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import io.quarkus.deployment.builditem.ExtensionSslNativeSupportBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.IndexDependencyBuildItem;
import io.quarkus.deployment.builditem.RunTimeConfigBuilderBuildItem;
import io.quarkus.deployment.builditem.nativeimage.NativeImageProxyDefinitionBuildItem;
import io.quarkus.deployment.builditem.nativeimage.ReflectiveClassBuildItem;

public class AzureAppConfigurationProcessor {
    private static final DotName JSON_SERIALIZABLE = DotName.createSimple(JsonSerializable.class.getName());
    private static final String APP_CONFIGURATION_PACKAGE_PREFIX = "com.azure.data.appconfiguration.";

    @BuildStep
    public void feature(BuildProducer<FeatureBuildItem> feature) {
        feature.produce(new FeatureBuildItem("azure-app-configuration"));
    }

    @BuildStep
    public void enableSsl(BuildProducer<ExtensionSslNativeSupportBuildItem> extensionSslNativeSupport) {
        extensionSslNativeSupport.produce(new ExtensionSslNativeSupportBuildItem("azure-app-configuration"));
    }

    @BuildStep
    public void azureAppConfigurationConfigFactory(BuildProducer<RunTimeConfigBuilderBuildItem> runTimeConfigBuilder) {
        runTimeConfigBuilder.produce(new RunTimeConfigBuilderBuildItem(AzureAppConfigurationConfigBuilder.class.getName()));
    }

    @BuildStep
    IndexDependencyBuildItem indexDependency() {
        return new IndexDependencyBuildItem("com.azure", "azure-data-appconfiguration");
    }

    @BuildStep
    void nativeImage(
            CombinedIndexBuildItem combinedIndex,
            BuildProducer<NativeImageProxyDefinitionBuildItem> nativeImageProxyDefinitions,
            BuildProducer<ReflectiveClassBuildItem> reflectiveClasses) {

        nativeImageProxyDefinitions.produce(new NativeImageProxyDefinitionBuildItem(
                List.of("com.azure.data.appconfiguration.implementation.ConfigurationClientImpl$ConfigurationClientService")));

        reflectiveClasses.produce(ReflectiveClassBuildItem.builder(
                ConfigurationSetting.class).fields().methods().build());

        // The Azure SDK deserializes its JsonSerializable models (e.g. KeyValue) through a static fromJson method
        // that it looks up reflectively: when it cannot find it, it falls back to Jackson databind, which fails.
        String[] jsonSerializableModels = combinedIndex.getIndex().getAllKnownImplementors(JSON_SERIALIZABLE).stream()
                .map(classInfo -> classInfo.name().toString())
                .filter(name -> name.startsWith(APP_CONFIGURATION_PACKAGE_PREFIX))
                .toArray(String[]::new);
        reflectiveClasses.produce(ReflectiveClassBuildItem.builder(jsonSerializableModels)
                .reason(getClass().getName())
                .methods().build());
    }
}
