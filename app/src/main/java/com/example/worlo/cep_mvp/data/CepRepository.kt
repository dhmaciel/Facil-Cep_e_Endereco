package com.example.worlo.cep_mvp.data

import android.util.Log
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.example.worlo.cep_mvp.main.web_api.ApiInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Repository for CEP (postal code) operations
 * Replaces AsyncTask-based approach with Coroutines
 */
class CepRepository(private val apiService: ApiInterface) {

    companion object {
        private const val TAG = "CepRepository"
    }

    /**
     * Performs a CEP search using coroutines
     * @param cep The postal code to search for
     * @return Result containing the search result or error
     */
    suspend fun searchByCep(cep: String): Result<ResultadoPesquisa> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.realizarPesquisaPorCep(cep).execute()
            if (response.isSuccessful) {
                val result = response.body()
                if (result != null && result.isResultadoPesquisaValido) {
                    Result.success(result)
                } else {
                    Result.failure(Exception("CEP não encontrado ou inválido"))
                }
            } else {
                Result.failure(Exception("Erro ao conectar com o servidor (${response.code()})"))
            }
        } catch (e: UnknownHostException) {
            Log.e(TAG, "Error searching by CEP - No internet connection", e)
            Result.failure(Exception("Erro de conexão. Verifique sua internet"))
        } catch (e: SocketTimeoutException) {
            Log.e(TAG, "Error searching by CEP - Timeout", e)
            Result.failure(Exception("Tempo de conexão esgotado. Tente novamente"))
        } catch (e: Exception) {
            Log.e(TAG, "Error searching by CEP", e)
            Result.failure(Exception("Erro ao buscar CEP. Tente novamente"))
        }
    }

    /**
     * Performs an address search using coroutines
     * @param uf State abbreviation
     * @param cidade City name
     * @param logradouro Street name
     * @return Result containing the list of search results or error
     */
    suspend fun searchByAddress(
        uf: String,
        cidade: String,
        logradouro: String
    ): Result<List<ResultadoPesquisa>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.realizarPesquisaPorEndereco(uf, cidade, logradouro).execute()
            if (response.isSuccessful) {
                val results = response.body()
                if (!results.isNullOrEmpty() && results.any { it.isResultadoPesquisaValido }) {
                    Result.success(results)
                } else {
                    Result.failure(Exception("Nenhum endereço encontrado"))
                }
            } else {
                Result.failure(Exception("Erro ao conectar com o servidor (${response.code()})"))
            }
        } catch (e: UnknownHostException) {
            Log.e(TAG, "Error searching by address - No internet connection", e)
            Result.failure(Exception("Erro de conexão. Verifique sua internet"))
        } catch (e: SocketTimeoutException) {
            Log.e(TAG, "Error searching by address - Timeout", e)
            Result.failure(Exception("Tempo de conexão esgotado. Tente novamente"))
        } catch (e: Exception) {
            Log.e(TAG, "Error searching by address", e)
            Result.failure(Exception("Erro ao buscar endereço. Tente novamente"))
        }
    }
}
