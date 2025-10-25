package alanacarolayne.com.github.crypto_monitor_jetpack.service

import alanacarolayne.com.github.crypto_monitor_jetpack.model.TickerResponse
import retrofit2.Response
import retrofit2.http.GET

interface MercadoBitcoinService {
    @GET("api/BTC/ticker/")
    suspend fun getTicker(): Response<TickerResponse>
}