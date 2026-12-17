package it.pagopa.ecommerce.helpdesk.configurations

import com.fasterxml.jackson.databind.ObjectMapper
import io.opentelemetry.api.trace.Tracer
import it.pagopa.ecommerce.commons.client.NpgClient
import it.pagopa.ecommerce.commons.client.WebClientTransport
import it.pagopa.ecommerce.commons.generated.npg.v1.ApiClient
import it.pagopa.ecommerce.commons.generated.npg.v1.api.PaymentServicesApi
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.util.DefaultUriBuilderFactory

@Configuration
class PaymentGatewayConfig {
    @Bean(name = ["NpgApiWebClient"])
    fun npgApiWebClient(
        @Value("\${npg.uri}") npgClientUrl: String,
        @Value("\${npg.readTimeout}") npgWebClientReadTimeout: Int,
        @Value("\${npg.connectionTimeout}") npgWebClientConnectionTimeout: Int
    ): PaymentServicesApi {
        val defaultUriBuilderFactory = DefaultUriBuilderFactory()
        defaultUriBuilderFactory.encodingMode = DefaultUriBuilderFactory.EncodingMode.NONE

        val webClient =
            ApiClient.buildWebClientBuilder()
                .clientConnector(
                    WebClientTransport.connector(
                        npgWebClientReadTimeout,
                        npgWebClientConnectionTimeout
                    )
                )
                .uriBuilderFactory(defaultUriBuilderFactory)
                .baseUrl(npgClientUrl)
                .build()

        return PaymentServicesApi(ApiClient(webClient).setBasePath(npgClientUrl))
    }

    @Bean
    fun npgClient(
        paymentServicesApi: PaymentServicesApi,
        tracer: Tracer,
        objectMapper: ObjectMapper
    ): NpgClient {
        return NpgClient(paymentServicesApi, tracer, objectMapper)
    }
}
