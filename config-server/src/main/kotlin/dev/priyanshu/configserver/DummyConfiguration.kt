package dev.priyanshu.configserver

import org.springframework.cloud.config.server.environment.MongoDbEnvironmentRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DummyConfiguration(
    // Autoconfigured by Spring Cloud Config Server when profile = mongodb
    private val environmentRepository: MongoDbEnvironmentRepository,
    // it unlikely that MongoDbEnvironmentRepository should be created via a user defined bean method
    // org.springframework.cloud.config.server.config.MongoRepositoryConfiguration.mongoDbEnvironmentRepository
    // creates the bean when profile "mongo" is used, it doesn't check if bean already exist.

    // Ideally it could be used custom Properties bean and then using them in Configuration class.
    // But then we dont have the same level of flexibility as that of @Value

    // Need to look more into it.
) {

    /**
     * Calls MongoDbEnvironmentRepository.findOne() which:
     *  1. Queries the `config` collection for documents matching app / profile / label
     *  2. Builds a Spring [org.springframework.cloud.config.environment.Environment]
     *     with one PropertySource per matched document
     *  3. Each PropertySource.source is already a Map<String, Any> of the
     *     flattened `properties` field from the MongoDB document
     *
     * Result for the document:
     *  { "application":"myapp", "profile":"default", "label":"master",
     *    "properties":{"property1":"value1","property2":"value2"} }
     *
     *  → { "property1" -> "value1", "property2" -> "value2" }
     */
    @Bean
    fun propertiesFromMongo(): Map<String, Any> {
        val environment = environmentRepository.findOne(
            /* application */ "myapp",
            /* profile     */ "default",
            /* label       */ "master",
        )

        // An Environment may contain multiple PropertySources (one per matched doc).
        // Merge all of them into a single map; later sources win on key collision.
        return environment.propertySources
            .flatMap { it.source.entries }
            .associate { it.key.toString() to (it.value ?: "") }
    }
}