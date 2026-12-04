package com.example.network

import com.example.model.GitHubWorkflowRunSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

object GitHubCompilerClient {

    const val WORKFLOW_PATH = ".github/workflows/android-build.yml"

    val WORKFLOW_YAML_CONTENT = """
        name: Android App APK Compiler

        on:
          push:
            branches: [ "main", "master" ]
            tags: [ "v*.*.*" ]
          pull_request:
            branches: [ "main", "master" ]
          workflow_dispatch:
            inputs:
              build_variant:
                description: "Android Build Variant to Compile (debug or release)"
                required: true
                default: "debug"
                type: choice
                options:
                  - debug
                  - release

        permissions:
          contents: write
          actions: read

        jobs:
          compile-android-apk:
            name: Compile MedGlass Rx Android APK
            runs-on: ubuntu-latest

            steps:
              - name: Checkout Repository
                uses: actions/checkout@v4

              - name: Set up JDK 21
                uses: actions/setup-java@v4
                with:
                  distribution: "temurin"
                  java-version: "21"

              - name: Set up Android SDK
                uses: android-actions/setup-android@v3

              - name: Install Android SDK Platform 36 & Build Tools
                run: |
                  yes | sdkmanager --licenses > /dev/null || true
                  sdkmanager "platforms;android-36" "build-tools;36.0.0" || sdkmanager "platforms;android-35" "build-tools;35.0.0"

              - name: Set up Gradle 9.3.1
                uses: gradle/actions/setup-gradle@v4
                with:
                  gradle-version: "9.3.1"

              - name: Ensure .env file exists from .env.example
                run: |
                  if [ ! -f .env ] && [ -f .env.example ]; then
                    cp .env.example .env
                  fi

              - name: Ensure debug.keystore exists for APK signing
                run: |
                  if [ ! -f debug.keystore ]; then
                    keytool -genkeypair -v \
                      -keystore debug.keystore \
                      -storepass android \
                      -alias androiddebugkey \
                      -keypass android \
                      -keyalg RSA \
                      -keysize 2048 \
                      -validity 10000 \
                      -dname "CN=Android Debug,O=Android,C=US"
                  fi

              - name: Compile Debug APK
                if: ${'$'}{{ github.event.inputs.build_variant != 'release' }}
                run: gradle :app:assembleDebug --no-daemon --stacktrace

              - name: Upload Compiled MedGlass Rx APK Artifact
                uses: actions/upload-artifact@v4
                with:
                  name: MedGlass-Rx-Android-APK
                  path: app/build/outputs/apk/**/*.apk
                  if-no-files-found: error
                  retention-days: 30
    """.trimIndent()

    suspend fun fetchWorkflowRuns(
        ownerRepo: String,
        token: String
    ): Result<List<GitHubWorkflowRunSummary>> = withContext(Dispatchers.IO) {
        val cleanedRepo = ownerRepo.trim().removePrefix("https://github.com/").trim('/')
        if (!cleanedRepo.contains("/") || cleanedRepo.split("/").size != 2) {
            return@withContext Result.failure(
                IllegalArgumentException("Enter repository as owner/repo (e.g. username/medglass-rx)")
            )
        }

        val urlString = "https://api.github.com/repos/$cleanedRepo/actions/runs?per_page=5"
        var connection: HttpURLConnection? = null
        return@withContext try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "MedGlass-Rx-Android-Compiler")
                if (token.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer ${token.trim()}")
                }
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val bodyStr = stream?.let { input ->
                BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)).use { it.readText() }
            }.orEmpty()

            if (code !in 200..299) {
                val msg = try {
                    JSONObject(bodyStr).optString("message", "HTTP $code")
                } catch (_: Exception) {
                    "HTTP $code"
                }
                return@withContext Result.failure(IllegalStateException("GitHub API ($code): $msg"))
            }

            val root = JSONObject(bodyStr)
            val runsArray = root.optJSONArray("workflow_runs")
            val list = mutableListOf<GitHubWorkflowRunSummary>()
            if (runsArray != null) {
                for (i in 0 until runsArray.length()) {
                    val item = runsArray.getJSONObject(i)
                    val id = item.optLong("id")
                    val name = item.optString("name", "Android App APK Compiler")
                    val status = item.optString("status", "unknown")
                    val conclusion = if (item.isNull("conclusion")) "" else item.optString("conclusion", "")
                    val branch = item.optString("head_branch", "main")
                    val sha = item.optString("head_sha", "").take(7)
                    val createdAt = item.optString("created_at", "")
                    val htmlUrl = item.optString("html_url", "https://github.com/$cleanedRepo/actions")
                    list.add(
                        GitHubWorkflowRunSummary(
                            id = id,
                            name = name,
                            status = status,
                            conclusion = conclusion,
                            headBranch = branch,
                            headShaShort = sha,
                            createdAt = createdAt,
                            htmlUrl = htmlUrl
                        )
                    )
                }
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun triggerApkCompileWorkflow(
        ownerRepo: String,
        branch: String,
        workflowFileName: String,
        buildVariant: String,
        token: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanedRepo = ownerRepo.trim().removePrefix("https://github.com/").trim('/')
        if (!cleanedRepo.contains("/") || cleanedRepo.split("/").size != 2) {
            return@withContext Result.failure(
                IllegalArgumentException("Enter repository as owner/repo (e.g. username/medglass-rx)")
            )
        }
        if (token.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("A GitHub Personal Access Token (with actions:write) is required to trigger remote workflow_dispatch builds.")
            )
        }

        val wf = workflowFileName.trim().ifBlank { "android-build.yml" }
        val refBranch = branch.trim().ifBlank { "main" }
        val urlString = "https://api.github.com/repos/$cleanedRepo/actions/workflows/$wf/dispatches"

        val payloadJson = JSONObject().apply {
            put("ref", refBranch)
            put("inputs", JSONObject().apply {
                put("build_variant", buildVariant)
            })
        }.toString()

        var connection: HttpURLConnection? = null
        return@withContext try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 20000
                doOutput = true
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "MedGlass-Rx-Android-Compiler")
                setRequestProperty("Authorization", "Bearer ${token.trim()}")
            }

            OutputStreamWriter(connection.outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write(payloadJson)
                writer.flush()
            }

            val code = connection.responseCode
            if (code == 204 || code in 200..299) {
                Result.success("Triggered GitHub Actions APK compile ($buildVariant) on $cleanedRepo@$refBranch")
            } else {
                val errBody = connection.errorStream?.let { input ->
                    BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)).use { it.readText() }
                }.orEmpty()
                val msg = try {
                    JSONObject(errBody).optString("message", "HTTP $code")
                } catch (_: Exception) {
                    "HTTP $code"
                }
                Result.failure(IllegalStateException("GitHub Dispatch failed ($code): $msg"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
