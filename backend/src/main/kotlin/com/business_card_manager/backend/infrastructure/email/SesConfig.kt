package com.business_card_manager.backend.infrastructure.email

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.ses.SesClient
import java.net.URI

@Configuration
class SesConfig(
    @Value("\${aws.ses.endpoint}") private val endpoint: String,
    @Value("\${aws.ses.region}") private val region: String,
    @Value("\${aws.ses.access-key}") private val accessKey: String,
    @Value("\${aws.ses.secret-key}") private val secretKey: String
) {

    @Bean
    fun sesClient(): SesClient {
        val credentials = AwsBasicCredentials.create(accessKey, secretKey)
        val builder = SesClient.builder()
            .region(Region.of(region))
            .credentialsProvider(StaticCredentialsProvider.create(credentials))

        if (endpoint.isNotEmpty() && (endpoint.startsWith("http://") || endpoint.startsWith("https://"))) {
            builder.endpointOverride(URI.create(endpoint))
        }

        return builder.build()
    }
}
