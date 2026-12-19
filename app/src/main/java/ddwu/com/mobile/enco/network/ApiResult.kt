package ddwu.com.mobile.enco.network

sealed interface ApiResult<out T> {

    data class Success<T>(val data: T) : ApiResult<T>

    sealed interface Error : ApiResult<Nothing>
    
    data class HttpError(val code: Int) : Error

    data class UnexpectedError(
        val cause: Exception
    ) : Error

    object NetworkError : Error
}