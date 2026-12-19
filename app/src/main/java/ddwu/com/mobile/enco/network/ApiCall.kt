package ddwu.com.mobile.enco.network

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

suspend fun <T> apiCall(request: suspend () -> T): ApiResult<T> {
    return try {
        val response = request()
        ApiResult.Success(response)
    } catch (e: CancellationException) {
        throw e
    } catch (_: IOException) {
        ApiResult.NetworkError
    } catch (e: HttpException) {
        ApiResult.HttpError(e.code())
    } catch (e: Exception) {
        ApiResult.UnexpectedError(e)
    }
}